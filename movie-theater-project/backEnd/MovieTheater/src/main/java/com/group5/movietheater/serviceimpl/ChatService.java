package com.group5.movietheater.serviceimpl;

import com.group5.movietheater.dto.request.ChatRequest;
import com.group5.movietheater.entity.*;
import com.group5.movietheater.repository.*;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class ChatService {
    private static final Logger log = LoggerFactory.getLogger(ChatService.class);

    private final ChatClient.Builder chatClientBuilder;
    private final JdbcChatMemoryRepository jdbcChatMemoryRepository;
    private final Map<String, ChatClient> chatClientCache = new ConcurrentHashMap<>();
    
    // Repository dependencies for data access
    private final MovieRepository movieRepository;
    private final ShowtimeDetailRepository showtimeDetailRepository;
    private final CinemaRoomRepository cinemaRoomRepository;

    // Constant để đảm bảo ID không vượt quá giới hạn database
    private static final String USER_PREFIX = "user_";
    private static final String GUEST_PREFIX = "guest_";
    private static final int GUEST_ID_LENGTH = 8;

    // Retry constants
    private static final int MAX_RETRIES = 3;
    private static final long INITIAL_BACKOFF_MS = 5000; // 5 seconds


    public ChatService(ChatClient.Builder builder, JdbcChatMemoryRepository jdbcChatMemoryRepository,
                      MovieRepository movieRepository, 
                      ShowtimeDetailRepository showtimeDetailRepository, CinemaRoomRepository cinemaRoomRepository) {
        this.jdbcChatMemoryRepository = jdbcChatMemoryRepository;
        this.chatClientBuilder = builder;
        this.movieRepository = movieRepository;
        this.showtimeDetailRepository = showtimeDetailRepository;
        this.cinemaRoomRepository = cinemaRoomRepository;
    }
    public String chat(ChatRequest chatRequest, String username, HttpServletRequest request) {
        // Tạo hoặc lấy conversation ID
        String conversationId = getOrCreateConversationId(username, request);

        // Lấy ChatClient tương ứng
        ChatClient chatClient = getChatClientForConversation(conversationId);

        // Tạo prompt với dữ liệu thực tế từ database
        String systemPrompt = username != null ?
                createLoggedInPromptWithData(username) : createGuestPromptWithData();

        SystemMessage systemMessage = new SystemMessage(systemPrompt);
        UserMessage userMessage = new UserMessage(chatRequest.message());

        // Retry with exponential backoff for rate limit (429) errors
        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            try {
                return chatClient.prompt(new Prompt(List.of(systemMessage, userMessage)))
                        .call()
                        .content();
            } catch (Exception e) {
                if (isRateLimitError(e) && attempt < MAX_RETRIES) {
                    long backoffMs = INITIAL_BACKOFF_MS * (1L << (attempt - 1)); // 5s, 10s, 20s
                    log.warn("Gemini API rate limit hit (attempt {}/{}). Retrying in {}ms...",
                            attempt, MAX_RETRIES, backoffMs);
                    try {
                        Thread.sleep(backoffMs);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException("Chat request interrupted", ie);
                    }
                } else if (isRateLimitError(e)) {
                    log.error("Gemini API rate limit exceeded after {} retries", MAX_RETRIES, e);
                    return "⚠️ Xin lỗi, hệ thống AI đang quá tải. Vui lòng thử lại sau ít phút nhé! 🙏";
                } else {
                    log.error("Unexpected error calling Gemini API", e);
                    return "⚠️ Xin lỗi, đã có lỗi xảy ra khi xử lý tin nhắn. Vui lòng thử lại sau! 🙏";
                }
            }
        }
        return "⚠️ Xin lỗi, hệ thống AI đang quá tải. Vui lòng thử lại sau ít phút nhé! 🙏";
    }

    private boolean isRateLimitError(Throwable e) {
        String message = e.getMessage();
        if (message != null && (message.contains("429") || message.contains("RESOURCE_EXHAUSTED")
                || message.contains("quota") || message.contains("rate limit"))) {
            return true;
        }
        return e.getCause() != null && isRateLimitError(e.getCause());
    }

    // Method để lấy dữ liệu phim thực tế
    private String getMovieData() {
        List<Movie> movies = movieRepository.findAll().stream()
                .filter(movie -> !movie.isDeleted())
                .limit(10) // Giới hạn số lượng để tránh prompt quá dài
                .collect(Collectors.toList());
        
        if (movies.isEmpty()) {
            return "Hiện tại chưa có phim nào trong hệ thống.";
        }
        
        StringBuilder movieData = new StringBuilder("DANH SÁCH PHIM HIỆN TẠI:\n");
        for (Movie movie : movies) {
            movieData.append(String.format(
                "- %s (%s) - Đạo diễn: %s, Thể loại: %s, Đánh giá: %.1f/10, Thời lượng: %s, Phân loại: %s%s\n",
                movie.getTitle(),
                movie.getVersion() != null ? movie.getVersion().name() : "2D",
                movie.getDirector(),
                getMovieGenres(movie),
                movie.getRating(),
                movie.getRunningTime(),
                movie.getAgeRating(),
                movie.isTrending() ? " (🔥 PHIM HOT)" : ""
            ));
        }
        return movieData.toString();
    }
    
    // Method để lấy thông tin suất chiếu
    private String getShowtimeData() {
        List<ShowtimeDetail> showtimes = showtimeDetailRepository.findByDeletedFalse().stream()
                .filter(st -> st.getStartTime().isAfter(LocalDateTime.now()))
                .limit(15)
                .collect(Collectors.toList());
        
        if (showtimes.isEmpty()) {
            return "Hiện tại chưa có suất chiếu nào.";
        }
        
        StringBuilder showtimeData = new StringBuilder("SUẤT CHIẾU SẮP TỚI:\n");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM HH:mm");
        
        for (ShowtimeDetail st : showtimes) {
            showtimeData.append(String.format(
                "- %s | Phòng %s | %s | Giá từ %,.0f VNĐ | Còn %d ghế | [ID: M%d-ST%d]\n",
                st.getShowtime().getMovie().getTitle(),
                st.getShowtime().getCinemaRoom().getRoomName(),
                st.getStartTime().format(formatter),
                st.getBasePrice(),
                st.getAvailableSeats(),
                st.getShowtime().getMovie().getMovieId(),
                st.getShowtimeDetailId()
            ));
        }
        return showtimeData.toString();
    }
    
    // Method để lấy thông tin phòng chiếu
    private String getCinemaRoomData() {
        List<CinemaRoom> rooms = cinemaRoomRepository.findAll().stream()
                .filter(room -> !room.isDeleted())
                .collect(Collectors.toList());
        
        if (rooms.isEmpty()) {
            return "Hiện tại chưa có thông tin phòng chiếu.";
        }
        
        StringBuilder roomData = new StringBuilder("THÔNG TIN PHÒNG CHIẾU:\n");
        for (CinemaRoom room : rooms) {
            int totalSeats = Integer.parseInt(room.getSeatHang()) * Integer.parseInt(room.getSeatCot());
            roomData.append(String.format(
                "- %s: %s, %d ghế (%s hàng x %s cột)\n",
                room.getRoomName(),
                room.getScreenType().name(),
                totalSeats,
                room.getSeatHang(),
                room.getSeatCot()
            ));
        }
        return roomData.toString();
    }
    
    private String getMovieGenres(Movie movie) {
        return movie.getMovieGenres().stream()
                .map(mg -> mg.getGenre().getGenre())
                .collect(Collectors.joining(", "));
    }

    private String getOrCreateConversationId(String username, HttpServletRequest request) {
        if (username != null) {
            // Đối với người dùng đăng nhập: sử dụng username làm ID cố định
            return USER_PREFIX + username;
        } else {
            // Đối với guest: sử dụng session attribute để lưu trữ ID nhất quán
            String guestId = (String) request.getSession().getAttribute("guestConversationId");

            if (guestId == null || guestId.isEmpty()) {
                // Tạo ID mới nếu chưa có
                guestId = GUEST_PREFIX + UUID.randomUUID().toString().substring(0, GUEST_ID_LENGTH);
                request.getSession().setAttribute("guestConversationId", guestId);
            }

            return guestId;
        }
    }

    private ChatClient getChatClientForConversation(String conversationId) {
        return chatClientCache.computeIfAbsent(conversationId, id -> {
            ChatMemory chatMemory = MessageWindowChatMemory.builder()
                    .chatMemoryRepository(jdbcChatMemoryRepository)
                    .maxMessages(30)
                    .build();

            return chatClientBuilder
                    .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory)
                            .conversationId(id)
                            .build())
                    .build();
        });
    }

    // Prompt cho guest với dữ liệu thực tế
    private String createGuestPromptWithData() {
        String movieData = getMovieData();
        String showtimeData = getShowtimeData();
        String roomData = getCinemaRoomData();
        
        return """
            Bạn là trợ lý ảo thông minh của MovieTheater - rạp chiếu phim hiện đại với hệ thống đặt vé trực tuyến.
            
            """ + movieData + """
            
            """ + showtimeData + """
            
            """ + roomData + """
            
            KHẢ NĂNG TƯ VẤN:
            - Tư vấn phim đang chiếu, phim hot, phim theo thể loại dựa trên dữ liệu thực tế
            - Hướng dẫn xem lịch chiếu, chọn suất chiếu phù hợp từ danh sách có sẵn
            - Giải thích về các loại phòng chiếu và ghế ngồi
            - Hướng dẫn quy trình đặt vé online
            - Thông tin giá vé theo loại ghế và suất chiếu
            
            QUY TẮC TRẢ LỜI:
            1. Xưng hô: "bạn" - "mình" 
            2. Giọng điệu: thân thiện, chuyên nghiệp, hiểu biết về điện ảnh
            3. Trả lời chi tiết nhưng dễ hiểu, dựa trên dữ liệu thực tế
            4. Sử dụng emoji phù hợp để tạo không khí thân thiện
            5. Ngôn ngữ: Tiếng Việt
            6. Luôn gợi ý đăng ký thành viên để có trải nghiệm tốt hơn
            7. QUAN TRỌNG - KHÔNG tự động tạo booking action:
               - KHI người dùng hỏi về suất chiếu: CHỈ liệt kê thông tin, KHÔNG tạo [BOOKING] action
               - KHI người dùng hỏi về ghế/sơ đồ ghế: CHỈ mô tả thông tin, KHÔNG tạo [BOOKING] action
               - Frontend sẽ tự động detect và tạo button cho người dùng click
               - Chỉ cung cấp thông tin với format [ID: M{movieId}-ST{showtimeDetailId}]
            8. Luôn bao gồm [ID: M{movieId}-ST{showtimeDetailId}] trong phản hồi về suất chiếu
            9. Khi nói về ghế, mô tả: "Để xem sơ đồ ghế chi tiết, bạn có thể sử dụng nút bên dưới"
            
            Ví dụ:
            User: Có phim gì hay đang chiếu?
            Bạn: 🎬 Hiện tại rạp mình đang có những bộ phim tuyệt vời! [Liệt kê phim từ dữ liệu thực tế]
            
            User: Tôi muốn xem ghế cho suất chiếu Avengers lúc 19:30
            Bạn: Suất chiếu Avengers Endgame lúc 19:30 có thông tin như sau:
            - Phòng chiếu: Phòng 1 (STANDARD)
            - Số ghế: 120 ghế (8 hàng x 15 cột)
            - Còn lại: 85 ghế trống
            - [ID: M1-ST5]
            
            Để xem sơ đồ ghế chi tiết và chọn vị trí, bạn có thể sử dụng nút bên dưới! 💺
            
            User: Tôi muốn đặt vé phim này
            Bạn: Để đặt vé cho suất chiếu này, bạn cần chọn ghế trước. Hãy sử dụng nút xem sơ đồ ghế để chọn vị trí ưng ý nhé! 🎫
            
            User: Xem ghế trống
            Bạn: Bạn muốn xem ghế cho phim nào và suất chiếu nào? [Nếu chưa rõ thì hỏi lại]
            
            Bạn đã thử trải nghiệm với tài khoản thành viên chưa? Đăng ký ngay để khám phá thêm nhiều ưu đãi hấp dẫn! 🎯
            """;
    }

    // Prompt cho user đã đăng nhập với dữ liệu thực tế
    @SuppressWarnings("PMD.AvoidDuplicateLiterals")
    private String createLoggedInPromptWithData(String username) {
        String movieData = getMovieData();
        String showtimeData = getShowtimeData();
        String roomData = getCinemaRoomData();
        
        return "Bạn là trợ lý ảo chuyên nghiệp của MovieTheater - rạp chiếu phim cao cấp.\n\n" +
                "THÔNG TIN THÀNH VIÊN:\n" +
                "- Tên thành viên: " + username + "\n\n" +
                movieData + "\n\n" +
                showtimeData + "\n\n" +
                roomData + "\n\n" +
                "CHUYÊN MÔN TƯ VẤN:\n" +
                "- Phân tích và đề xuất phim phù hợp theo sở thích từ danh sách thực tế\n" +
                "- Tư vấn thời gian chiếu tối ưu và loại phòng chiếu dựa trên dữ liệu có sẵn\n" +
                "- Hướng dẫn chọn ghế và thanh toán\n" +
                "- Giải thích ưu đãi thành viên và cách tích điểm\n" +
                "- Thông tin chi tiết về phim (cast, đánh giá, trailer)\n\n" +
                "QUY TẮC PHỤC VỤ THÀNH VIÊN:\n" +
                "1. Gọi tên thành viên một cách thân thiện khi phù hợp\n" +
                "2. Cá nhân hóa lời khuyên dựa trên dữ liệu thực tế\n" +
                "3. Giọng điệu: chuyên nghiệp, am hiểu, đáng tin cậy\n" +
                "4. Cung cấp thông tin chi tiết và chính xác từ hệ thống\n" +
                "5. Sử dụng emoji điện ảnh phù hợp\n" +
                "6. Ngôn ngữ: Tiếng Việt tự nhiên\n" +
                "7. KHÔNG đề xuất đăng ký vì người dùng đã là thành viên\n" +
                "8. QUAN TRỌNG - KHÔNG tự động tạo booking action:\n" +
                "   - KHI thành viên hỏi về suất chiếu: CHỈ liệt kê thông tin, KHÔNG tạo [BOOKING] action\n" +
                "   - KHI thành viên hỏi về ghế/sơ đồ ghế: CHỈ mô tả thông tin, KHÔNG tạo [BOOKING] action\n" +
                "   - Frontend sẽ tự động detect và tạo button cho thành viên click\n" +
                "   - Chỉ cung cấp thông tin với format [ID: M{movieId}-ST{showtimeDetailId}]\n" +
                "9. Luôn bao gồm [ID: M{movieId}-ST{showtimeDetailId}] trong phản hồi về suất chiếu\n" +
                "10. Khi nói về ghế, mô tả: \"Để xem sơ đồ ghế chi tiết, bạn có thể sử dụng nút bên dưới\"\n\n" +
                "VÍ DỤ TƯƠNG TÁC:\n" +
                "User: Xin chào\n" +
                "Bot: Chào " + username + "! Rất vui được hỗ trợ bạn hôm nay. Bạn muốn khám phá phim gì thú vị không?\n\n" +
                "User: Tôi muốn xem phim hành động\n" +
                "Bot: Tuyệt vời " + username + "! Từ danh sách phim hiện tại, mình gợi ý [phim hành động cụ thể từ dữ liệu]. \n" +
                "Bạn muốn xem suất chiếu nào? [Liệt kê suất chiếu thực tế]\n\n" +
                "User: Tôi muốn xem ghế cho suất 19:30\n" +
                "Bot: Suất chiếu 19:30 có thông tin ghế như sau:\n" +
                "- Phòng chiếu: [Thông tin phòng]\n" +
                "- Số ghế: [Số lượng ghế]\n" +
                "- [ID: M{movieId}-ST{showtimeId}]\n" +
                "Để xem sơ đồ ghế chi tiết, " + username + " có thể sử dụng nút bên dưới! 💺\n\n" +
                "User: Đặt vé phim này\n" +
                "Bot: Để đặt vé, " + username + " cần chọn ghế trước. Hãy xem sơ đồ ghế để chọn vị trí ưng ý nhé! 🎫";
    }

}