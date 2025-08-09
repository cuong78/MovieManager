package com.group5.movietheater.serviceimpl;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

import com.group5.movietheater.entity.CinemaRoom;
import com.group5.movietheater.entity.Movie;
import com.group5.movietheater.entity.Showtime;
import com.group5.movietheater.entity.ShowtimeDetail;
import com.group5.movietheater.entity.ShowTimeDetailSeat;
import com.group5.movietheater.entity.Seat;
import com.group5.movietheater.enums.BookingStatus;
import com.group5.movietheater.enums.MovieVersion;
import com.group5.movietheater.enums.SeatStatus;
import com.group5.movietheater.enums.SeatType;
import com.group5.movietheater.repository.CinemaRoomRepository;
import com.group5.movietheater.repository.MovieRepository;
import com.group5.movietheater.repository.ShowtimeDetailRepository;
import com.group5.movietheater.repository.ShowtimeRepository;
import com.group5.movietheater.repository.SeatRepository;
import com.group5.movietheater.repository.ShowTimeDetailSeatRepository;
import com.group5.movietheater.repository.BookingRepository;
import jakarta.transaction.Transactional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.group5.movietheater.dto.internal.MoviePriority;
import com.group5.movietheater.dto.internal.TimeSlot;
import com.group5.movietheater.dto.request.ShowtimeGeneratorRequest;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.dto.response.ShowtimeGeneratorResponse;



import com.group5.movietheater.service.ShowtimeGeneratorService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class ShowtimeGeneratorServiceImpl implements ShowtimeGeneratorService {

    // Constants for showtime scheduling
    private static final LocalTime CINEMA_OPEN = LocalTime.of(8, 0);
    private static final LocalTime LAST_SHOW_START = LocalTime.of(23, 0);
    private static final int CLEANUP_BUFFER_MINUTES = 15;
    private static final int MIN_SHOWTIMES_PER_DAY = 2;
    private static final int MAX_SHOWTIMES_PER_DAY = 6;
    private static final int TIME_SLOT_INTERVAL = 30; // minutes

    // Golden hours pricing
    private static final LocalTime GOLDEN_START_MORNING = LocalTime.of(9, 0);
    private static final LocalTime GOLDEN_END_MORNING = LocalTime.of(11, 30);
    private static final LocalTime GOLDEN_START_EVENING = LocalTime.of(18, 0);
    private static final LocalTime GOLDEN_END_EVENING = LocalTime.of(22, 0);

    // Dynamic pricing constants
    private static final BigDecimal WEEKDAY_MORNING_PRICE = new BigDecimal("70000");
    private static final BigDecimal WEEKDAY_AFTERNOON_PRICE = new BigDecimal("85000");
    private static final BigDecimal WEDNESDAY_PRICE = new BigDecimal("75000");
    private static final BigDecimal WEEKEND_MORNING_PRICE = new BigDecimal("100000");
    private static final BigDecimal WEEKEND_AFTERNOON_PRICE = new BigDecimal("105000");
    private static final BigDecimal WEEKEND_EVENING_PRICE = new BigDecimal("110000");
    private static final BigDecimal WEEKDAY_3D_SURCHARGE = new BigDecimal("30000");
    private static final BigDecimal WEEKEND_3D_SURCHARGE = new BigDecimal("50000");
    private static final BigDecimal VIP_SEAT_SURCHARGE = new BigDecimal("10000");

    // Fix 1: Extract time literals as constants for calculateDynamicPrice method
    private static final int NOON_HOUR = 12;
    private static final int EVENING_START_HOUR = 17;

    // Fix 6: Extract rating and booking thresholds as constants
    private static final double HIGH_RATING_THRESHOLD = 4.0;
    private static final int HIGH_BOOKING_THRESHOLD = 5;

    // Repositories
    private final MovieRepository movieRepository;
    private final ShowtimeRepository showtimeRepository;
    private final ShowtimeDetailRepository showtimeDetailRepository;
    private final CinemaRoomRepository cinemaRoomRepository;
    private final SeatRepository seatRepository;
    private final ShowTimeDetailSeatRepository showTimeDetailSeatRepository;
    private final BookingRepository bookingRepository;

    @Override
    @Transactional
    public ResponseObject generateShowtimes(ShowtimeGeneratorRequest request) {
        try {
            if (log.isInfoEnabled()) {
                log.info(
                        "Starting showtime generation for {} movies across {} days",
                        request.getMovieIds().size(),
                        request.getDates().size());
            }

            // Validate request
            ResponseObject validation = validateRequest(request);
            if (validation.getStatusCode() != HttpStatus.OK.value()) {
                return validation;
            }

            // Get valid movies and rooms
            List<Movie> movies = getValidMovies(request.getMovieIds());
            List<CinemaRoom> cinemaRooms = cinemaRoomRepository.findAll();

            if (movies.isEmpty() || cinemaRooms.isEmpty()) {
                return createErrorResponse(movies.isEmpty() ? "No valid movies found" : "No cinema rooms available");
            }

            // Calculate priorities and generate schedule
            Map<Long, MoviePriority> priorities = calculateMoviePriorities(movies);
            long existingCount = countExistingShowtimes(request.getMovieIds(), request.getDates());

            // If basePrice is null, we'll calculate it per showtime
            boolean autoPrice = request.getBasePrice() == null;

            ShowtimeGeneratorResponse response = generateSchedule(
                    movies, cinemaRooms, request.getDates(), request.getBasePrice(), autoPrice, priorities);

            response.setExistingShowtimesSkipped(existingCount);

            return ResponseObject.builder()
                    .statusCode(HttpStatus.OK.value())
                    .message("Showtimes generated successfully")
                    .data(response)
                    .build();

        } catch (Exception e) {
            log.error("Showtime generation failed", e);
            return createErrorResponse("Error generating showtimes: " + e.getMessage());
        }
    }

    private ShowtimeGeneratorResponse generateSchedule(
            List<Movie> movies,
            List<CinemaRoom> cinemaRooms,
            List<LocalDate> dates,
            BigDecimal basePrice,
            boolean autoPrice,
            Map<Long, MoviePriority> priorities) {
        ShowtimeGeneratorResponse response = new ShowtimeGeneratorResponse();
        response.setShowtimesPerDate(new HashMap<>());
        response.setWarnings(new ArrayList<>());
        response.setShowtimesPerMovie(new HashMap<>());

        for (LocalDate date : dates) {
            List<ShowtimeDetail> existingDetails = showtimeDetailRepository.findByDeletedFalseAndStartTimeBetween(
                    date.atStartOfDay(), date.plusDays(1).atStartOfDay());

            // Create lookup maps for existing showtimes
            Map<Long, List<ShowtimeDetail>> byMovie = groupByMovie(existingDetails);
            Map<Long, Map<Long, List<ShowtimeDetail>>> byMovieAndRoom = groupByMovieAndRoom(existingDetails);

            // Sort movies by priority
            List<Movie> sortedMovies = sortByPriority(movies, priorities);

            // Schedule showtimes
            int generatedCount = scheduleForDate(
                    sortedMovies,
                    cinemaRooms,
                    date,
                    basePrice,
                    autoPrice,
                    priorities,
                    byMovie,
                    byMovieAndRoom,
                    response.getWarnings());

            response.getShowtimesPerDate().put(date, generatedCount);
        }

        // Count showtimes per movie
        movies.forEach(movie -> {
            int count = showtimeDetailRepository.countByMovieIdAndDates(movie.getMovieId(), dates);
            response.getShowtimesPerMovie().put(movie.getMovieId(), count);
        });

        response.setTotalShowtimesGenerated(response.getShowtimesPerDate().values().stream()
                .mapToInt(Integer::intValue)
                .sum());

        return response;
    }

    private int scheduleForDate(
            List<Movie> movies,
            List<CinemaRoom> cinemaRooms,
            LocalDate date,
            BigDecimal basePrice,
            boolean autoPrice,
            Map<Long, MoviePriority> priorities,
            Map<Long, List<ShowtimeDetail>> byMovie,
            Map<Long, Map<Long, List<ShowtimeDetail>>> byMovieAndRoom,
            List<String> warnings) {
        int generatedCount = 0;
        Map<Long, Integer> movieCounts = new HashMap<>();

        // First pass - ensure minimum showtimes
        for (Movie movie : movies) {
            MoviePriority priority = priorities.get(movie.getMovieId());
            int existing = byMovie.getOrDefault(movie.getMovieId(), List.of()).size();
            int needed = Math.max(0, MIN_SHOWTIMES_PER_DAY - existing);

            for (int i = 0; i < needed; i++) {
                if (scheduleSingleShowtime(movie, cinemaRooms, date, basePrice, autoPrice, priority, byMovieAndRoom)) {
                    generatedCount++;
                    movieCounts.merge(movie.getMovieId(), 1, Integer::sum);
                } else {
                    warnings.add(String.format(
                            "Failed to schedule minimum showtime for %s on %s (%d/%d attempts)",
                            movie.getTitle(), date, i + 1, needed));
                    break;
                }
            }
        }

        // Second pass - additional showtimes based on priority
        for (Movie movie : movies) {
            MoviePriority priority = priorities.get(movie.getMovieId());
            int current = movieCounts.getOrDefault(movie.getMovieId(), 0)
                    + byMovie.getOrDefault(movie.getMovieId(), List.of()).size();
            int additional = Math.min(priority.getRecommendedShowtimes() - current, MAX_SHOWTIMES_PER_DAY - current);

            for (int i = 0; i < additional; i++) {
                if (scheduleSingleShowtime(movie, cinemaRooms, date, basePrice, autoPrice, priority, byMovieAndRoom)) {
                    generatedCount++;
                } else {
                    break;
                }
            }
        }

        // Validate minimum requirements
        movies.forEach(movie -> {
            int total = movieCounts.getOrDefault(movie.getMovieId(), 0)
                    + byMovie.getOrDefault(movie.getMovieId(), List.of()).size();
            if (total < MIN_SHOWTIMES_PER_DAY) {
                warnings.add(String.format(
                        "Movie '%s' has only %d showtimes on %s (minimum %d required)",
                        movie.getTitle(), total, date, MIN_SHOWTIMES_PER_DAY));
            }
        });

        return generatedCount;
    }

    private boolean scheduleSingleShowtime(
            Movie movie,
            List<CinemaRoom> cinemaRooms,
            LocalDate date,
            BigDecimal basePrice,
            boolean autoPrice,
            MoviePriority priority,
            Map<Long, Map<Long, List<ShowtimeDetail>>> byMovieAndRoom) {
        List<Showtime> showtimes = getOrCreateShowtimes(movie, cinemaRooms);
        if (showtimes.isEmpty()) return false;

        // Sort rooms by least scheduled first
        showtimes.sort(Comparator.comparingInt(st -> byMovieAndRoom
                .getOrDefault(movie.getMovieId(), Map.of())
                .getOrDefault(st.getCinemaRoom().getCinemaRoomId(), List.of())
                .size()));

        for (Showtime showtime : showtimes) {
            List<TimeSlot> slots = findAvailableSlots(showtime, date, movie);
            if (slots.isEmpty()) continue;

            // Prefer golden hours for priority movies
            if (priority.isPreferGoldenHours()) {
                slots.sort(Comparator.comparing(TimeSlot::isGoldenHour).reversed());
            }

            for (TimeSlot slot : slots) {
                if (!hasOverlap(showtime, slot, byMovieAndRoom)) {
                    BigDecimal calculatedPrice = autoPrice
                            ? calculateDynamicPrice(slot.getStartTime(), movie.getVersion() == MovieVersion._3D)
                            : basePrice;
                    return createShowtimeWithSeats(showtime, slot, calculatedPrice, byMovieAndRoom);
                }
            }
        }
        return false;
    }

    private BigDecimal calculateDynamicPrice(LocalDateTime startTime, boolean is3D) {
        DayOfWeek dayOfWeek = startTime.getDayOfWeek();
        int hour = startTime.getHour();
        BigDecimal basePrice;

        // Base price based on day and time
        if (dayOfWeek == DayOfWeek.MONDAY || dayOfWeek == DayOfWeek.TUESDAY || dayOfWeek == DayOfWeek.THURSDAY) {
            // Fix 1: Replace literal 12 with constant
            if (hour < NOON_HOUR) { // Before 12:00
                basePrice = WEEKDAY_MORNING_PRICE;
            } else { // After 12:00
                basePrice = WEEKDAY_AFTERNOON_PRICE;
            }
        } else if (dayOfWeek == DayOfWeek.WEDNESDAY) {
            basePrice = WEDNESDAY_PRICE;
        } else { // Friday, Saturday, Sunday
            // Fix 2 & 3: Replace literals 12 and 17 with constants
            if (hour < NOON_HOUR) { // Before 12:00
                basePrice = WEEKEND_MORNING_PRICE;
            } else if (hour < EVENING_START_HOUR) { // 12:00-17:00
                basePrice = WEEKEND_AFTERNOON_PRICE;
            } else { // After 17:00
                basePrice = WEEKEND_EVENING_PRICE;
            }
        }

        // 3D surcharge
        if (is3D) {
            if (dayOfWeek == DayOfWeek.FRIDAY || dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY) {
                basePrice = basePrice.add(WEEKEND_3D_SURCHARGE);
            } else {
                basePrice = basePrice.add(WEEKDAY_3D_SURCHARGE);
            }
        }

        return basePrice;
    }

    private boolean createShowtimeWithSeats(
            Showtime showtime,
            TimeSlot slot,
            BigDecimal basePrice,
            Map<Long, Map<Long, List<ShowtimeDetail>>> byMovieAndRoom) {
        try {
            if (showtimeDetailRepository.existsByShowtimeAndStartTimeAndEndTime(
                    showtime, slot.getStartTime(), slot.getEndTime())) {
                return false;
            }

            List<Seat> seats = seatRepository.findByCinemaRoom(showtime.getCinemaRoom());

            // Create seat assignments with individual pricing
            List<ShowTimeDetailSeat> seatAssignments = seats.stream()
                    .map(seat -> {
                        BigDecimal seatPrice = basePrice;
                        if (seat.getType() == SeatType.VIP) {
                            seatPrice = seatPrice.add(VIP_SEAT_SURCHARGE);
                        }

                        return ShowTimeDetailSeat.builder()
                                .showtimeDetail(null) // Will be set after saving
                                .seat(seat)
                                .seatStatus(SeatStatus.AVAILABLE)
                                .price(seatPrice)
                                .build();
                    })
                    .collect(Collectors.toList());

            ShowtimeDetail detail = ShowtimeDetail.builder()
                    .showtime(showtime)
                    .basePrice(basePrice)
                    .startTime(slot.getStartTime())
                    .endTime(slot.getEndTime())
                    .availableSeats(seats.size())
                    .deleted(false)
                    .build();

            detail = showtimeDetailRepository.save(detail);

            // Set the showtimeDetail reference and save seats
            ShowtimeDetail finalDetail = detail;
            seatAssignments.forEach(sa -> sa.setShowtimeDetail(finalDetail));
            showTimeDetailSeatRepository.saveAll(seatAssignments);

            // Update tracking map
            byMovieAndRoom
                    .computeIfAbsent(showtime.getMovie().getMovieId(), k -> new HashMap<>())
                    .computeIfAbsent(showtime.getCinemaRoom().getCinemaRoomId(), k -> new ArrayList<>())
                    .add(detail);

            if (log.isInfoEnabled()) {
                log.info(
                        "Scheduled {} at {} in {} with base price {}",
                        showtime.getMovie().getTitle(),
                        slot.getStartTime(),
                        showtime.getCinemaRoom().getRoomName(),
                        basePrice);
            }

            return true;
        } catch (Exception e) {
            log.error("Failed to create showtime", e);
            return false;
        }
    }

    private List<TimeSlot> findAvailableSlots(Showtime showtime, LocalDate date, Movie movie) {
        List<TimeSlot> slots = new ArrayList<>();
        int duration = parseDuration(movie.getRunningTime());
        LocalDateTime current = date.atTime(CINEMA_OPEN);
        LocalDateTime dayEnd = date.atTime(LAST_SHOW_START);

        while (current.isBefore(dayEnd)) {
            LocalDateTime end = current.plusMinutes(duration);
            LocalDateTime endWithBuffer = end.plusMinutes(CLEANUP_BUFFER_MINUTES);

            if (!hasRoomConflict(
                    showtime.getCinemaRoom().getCinemaRoomId(),
                    current.minusMinutes(CLEANUP_BUFFER_MINUTES),
                    endWithBuffer)) {

                slots.add(TimeSlot.builder()
                        .startTime(current)
                        .endTime(end)
                        .isGoldenHour(isGoldenHour(current.toLocalTime()))
                        .cinemaRoomId(showtime.getCinemaRoom().getCinemaRoomId())
                        .isAvailable(true)
                        .build());
            }
            current = current.plusMinutes(TIME_SLOT_INTERVAL);
        }
        return slots;
    }

    private List<Showtime> getOrCreateShowtimes(Movie movie, List<CinemaRoom> rooms) {
        List<Showtime> existing = showtimeRepository.findByMovieMovieIdAndDeletedFalse(movie.getMovieId());
        if (!existing.isEmpty()) return existing;

        return rooms.stream()
                .map(room -> {
                    try {
                        return showtimeRepository.save(Showtime.builder()
                                .movie(movie)
                                .cinemaRoom(room)
                                .deleted(false)
                                .build());
                    } catch (Exception e) {
                        if (log.isWarnEnabled()) {
                            log.warn("Failed to create showtime for {} in {}", movie.getTitle(), room.getRoomName(), e);
                        }
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private boolean hasOverlap(
            Showtime showtime, TimeSlot slot, Map<Long, Map<Long, List<ShowtimeDetail>>> byMovieAndRoom) {
        return byMovieAndRoom
                .getOrDefault(showtime.getMovie().getMovieId(), Map.of())
                .getOrDefault(showtime.getCinemaRoom().getCinemaRoomId(), List.of())
                .stream()
                .anyMatch(sd -> !sd.getEndTime().isBefore(slot.getStartTime())
                        && !sd.getStartTime().isAfter(slot.getEndTime()));
    }

    private boolean hasRoomConflict(Long roomId, LocalDateTime start, LocalDateTime end) {
        return !showtimeDetailRepository
                .findOverlappingShowtimes(roomId, start, end)
                .isEmpty();
    }

    private boolean isGoldenHour(LocalTime time) {
        return time.isAfter(GOLDEN_START_MORNING.minusMinutes(1)) && time.isBefore(GOLDEN_END_MORNING.plusMinutes(1))
                || time.isAfter(GOLDEN_START_EVENING.minusMinutes(1)) && time.isBefore(GOLDEN_END_EVENING.plusMinutes(1));

    }

    private int parseDuration(String runningTime) {
        try {
            if (runningTime.contains("h")) {
                String[] parts = runningTime.split("h");
                int hours = Integer.parseInt(parts[0].trim());
                int minutes = parts.length > 1 ? Integer.parseInt(parts[1].replaceAll("\\D", "")) : 0;
                return hours * 60 + minutes;
            }
            return Integer.parseInt(runningTime.replaceAll("\\D", ""));
        } catch (Exception e) {
            // Fix 4: Guard log statement with level check
            if (log.isWarnEnabled()) {
                log.warn("Invalid duration format: {}, using default 120 minutes", runningTime);
            }
            return 120;
        }
    }

    private Map<Long, List<ShowtimeDetail>> groupByMovie(List<ShowtimeDetail> details) {
        return details.stream()
                .collect(Collectors.groupingBy(sd -> sd.getShowtime().getMovie().getMovieId()));
    }

    private Map<Long, Map<Long, List<ShowtimeDetail>>> groupByMovieAndRoom(List<ShowtimeDetail> details) {
        return details.stream()
                .collect(Collectors.groupingBy(
                        sd -> sd.getShowtime().getMovie().getMovieId(),
                        Collectors.groupingBy(
                                sd -> sd.getShowtime().getCinemaRoom().getCinemaRoomId())));
    }

    private List<Movie> sortByPriority(List<Movie> movies, Map<Long, MoviePriority> priorities) {
        return movies.stream()
                .sorted(Comparator.comparingDouble(
                        m -> -priorities.get(m.getMovieId()).getPriorityScore()))
                .collect(Collectors.toList());
    }

    private long countExistingShowtimes(List<Long> movieIds, List<LocalDate> dates) {
        return dates.stream()
                .mapToLong(date -> showtimeDetailRepository.countByMovieIdsAndDates(
                        movieIds, date.atStartOfDay(), date.plusDays(1).atStartOfDay()))
                .sum();
    }

    private ResponseObject validateRequest(ShowtimeGeneratorRequest request) {
        if (request.getMovieIds() == null || request.getMovieIds().isEmpty()) {
            return createErrorResponse("Movie IDs are required");
        }
        if (request.getDates() == null || request.getDates().isEmpty()) {
            return createErrorResponse("Dates are required");
        }
        if (request.getBasePrice() != null && request.getBasePrice().compareTo(BigDecimal.ZERO) <= 0) {
            return createErrorResponse("Base price must be positive if provided");
        }
        if (request.getDates().stream().anyMatch(date -> date.isBefore(LocalDate.now()))) {
            return createErrorResponse("Cannot schedule showtimes in the past");
        }
        return ResponseObject.builder()
                .statusCode(HttpStatus.OK.value())
                .message("Valid request")
                .build();
    }

    private List<Movie> getValidMovies(List<Long> movieIds) {
        return movieRepository.findAllById(movieIds).stream()
                .filter(movie -> !movie.isDeleted())
                .collect(Collectors.toList());
    }

    private Map<Long, MoviePriority> calculateMoviePriorities(List<Movie> movies) {
        return movies.stream().collect(Collectors.toMap(Movie::getMovieId, movie -> {
            int bookings = countBookings(movie.getMovieId());
            return MoviePriority.builder()
                    .movieId(movie.getMovieId())
                    .title(movie.getTitle())
                    .isTrending(movie.isTrending())
                    .successfulBookings(bookings)
                    .priorityScore(calculatePriorityScore(movie, bookings))
                    .recommendedShowtimes(calculateRecommendedShowtimes(movie, bookings))
                    .preferGoldenHours(movie.isTrending() || bookings > 0)
                    .build();
        }));
    }

    private int countBookings(Long movieId) {
        try {
            return bookingRepository.countSuccessfulBookingsByMovieId(
                    movieId, List.of(BookingStatus.CONFIRMED, BookingStatus.PAID));
        } catch (Exception e) {
            log.warn("Failed to count bookings for movie {}", movieId, e);
            return 0;
        }
    }

    private double calculatePriorityScore(Movie movie, int bookings) {
        double score = 1.0; // Base
        if (movie.isTrending()) score += 2.0;
        if (bookings > 0) score += Math.min(bookings * 0.1, 1.5);
        // Fix 5: Replace literal 4.0 with constant
        if (movie.getRating() > HIGH_RATING_THRESHOLD) score += 0.5;
        return score;
    }

    private int calculateRecommendedShowtimes(Movie movie, int bookings) {
        int base = MIN_SHOWTIMES_PER_DAY;
        if (movie.isTrending()) base += 2;
        // Fix 6: Replace literal 5 with constant
        if (bookings > HIGH_BOOKING_THRESHOLD) base += 1;
        return Math.min(base, MAX_SHOWTIMES_PER_DAY);
    }

    private ResponseObject createErrorResponse(String message) {
        return ResponseObject.builder()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .message(message)
                .build();
    }
}