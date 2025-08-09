package com.group5.movietheater.serviceimpl;

import com.group5.movietheater.dto.request.ShowtimeGeneratorRequest;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.entity.Movie;
import com.group5.movietheater.enums.MovieVersion;
import com.group5.movietheater.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.group5.movietheater.entity.CinemaRoom;
import com.group5.movietheater.entity.Seat;
import com.group5.movietheater.entity.Showtime;
import com.group5.movietheater.entity.ShowtimeDetail;
import com.group5.movietheater.entity.ShowTimeDetailSeat;
import com.group5.movietheater.dto.internal.TimeSlot;

class ShowtimeGeneratorServiceImplTest {
    @Mock
    private MovieRepository movieRepository;
    @Mock
    private ShowtimeRepository showtimeRepository;
    @Mock
    private ShowtimeDetailRepository showtimeDetailRepository;
    @Mock
    private CinemaRoomRepository cinemaRoomRepository;
    @Mock
    private SeatRepository seatRepository;
    @Mock
    private ShowTimeDetailSeatRepository showTimeDetailSeatRepository;
    @Mock
    private BookingRepository bookingRepository;

    @InjectMocks
    private ShowtimeGeneratorServiceImpl service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new ShowtimeGeneratorServiceImpl(
                movieRepository, showtimeRepository, showtimeDetailRepository,
                cinemaRoomRepository, seatRepository, showTimeDetailSeatRepository, bookingRepository
        );
    }

    @Test
    void testCalculateDynamicPrice_WeekdayMorning2D() {
        LocalDateTime mondayMorning = LocalDateTime.of(2024, 7, 22, 10, 0); // Monday
        BigDecimal price = invokeCalculateDynamicPrice(mondayMorning, false);
        assertEquals(new BigDecimal("70000"), price);
    }

    @Test
    void testCalculateDynamicPrice_WeekdayAfternoon3D() {
        LocalDateTime tuesdayAfternoon = LocalDateTime.of(2024, 7, 23, 15, 0); // Tuesday
        BigDecimal price = invokeCalculateDynamicPrice(tuesdayAfternoon, true);
        assertEquals(new BigDecimal("115000"), price); // 85000 + 30000
    }

    @Test
    void testCalculateDynamicPrice_Wednesday2D() {
        LocalDateTime wednesday = LocalDateTime.of(2024, 7, 24, 14, 0); // Wednesday
        BigDecimal price = invokeCalculateDynamicPrice(wednesday, false);
        assertEquals(new BigDecimal("75000"), price);
    }

    @Test
    void testCalculateDynamicPrice_WeekendMorning3D() {
        LocalDateTime saturdayMorning = LocalDateTime.of(2024, 7, 27, 9, 0); // Saturday
        BigDecimal price = invokeCalculateDynamicPrice(saturdayMorning, true);
        assertEquals(new BigDecimal("150000"), price); // 100000 + 50000
    }

    @Test
    void testCalculateDynamicPrice_WeekendEvening2D() {
        LocalDateTime sundayEvening = LocalDateTime.of(2024, 7, 28, 20, 0); // Sunday
        BigDecimal price = invokeCalculateDynamicPrice(sundayEvening, false);
        assertEquals(new BigDecimal("110000"), price);
    }

    @Test
    void testParseDuration_HoursAndMinutes() {
        int duration = invokeParseDuration("2h15");
        assertEquals(135, duration);
    }

    @Test
    void testParseDuration_OnlyMinutes() {
        int duration = invokeParseDuration("120");
        assertEquals(120, duration);
    }

    @Test
    void testParseDuration_InvalidFormat() {
        int duration = invokeParseDuration("abc");
        assertEquals(120, duration); // fallback default
    }

    @Test
    void testIsGoldenHour_Morning() {
        boolean result = invokeIsGoldenHour(LocalTime.of(10, 0));
        assertTrue(result);
    }

    @Test
    void testIsGoldenHour_Evening() {
        boolean result = invokeIsGoldenHour(LocalTime.of(19, 0));
        assertTrue(result);
    }

    @Test
    void testIsGoldenHour_NotGolden() {
        boolean result = invokeIsGoldenHour(LocalTime.of(15, 0));
        assertFalse(result);
    }

    @Test
    void testCreateErrorResponse() {
        ResponseObject resp = invokeCreateErrorResponse("error");
        assertEquals(HttpStatus.BAD_REQUEST.value(), resp.getStatusCode());
        assertEquals("error", resp.getMessage());
    }

    @Test
    void testValidateRequest_MissingMovieIds() {
        ShowtimeGeneratorRequest req = new ShowtimeGeneratorRequest();
        req.setMovieIds(null);
        req.setDates(List.of());
        ResponseObject resp = invokeValidateRequest(req);
        assertEquals(HttpStatus.BAD_REQUEST.value(), resp.getStatusCode());
        assertTrue(resp.getMessage().contains("Movie IDs"));
    }

    @Test
    void testValidateRequest_MissingDates() {
        ShowtimeGeneratorRequest req = new ShowtimeGeneratorRequest();
        req.setMovieIds(List.of(1L));
        req.setDates(null);
        ResponseObject resp = invokeValidateRequest(req);
        assertEquals(HttpStatus.BAD_REQUEST.value(), resp.getStatusCode());
        assertTrue(resp.getMessage().contains("Dates"));
    }

    @Test
    void testValidateRequest_BasePriceNonPositive() {
        ShowtimeGeneratorRequest req = new ShowtimeGeneratorRequest();
        req.setMovieIds(List.of(1L));
        req.setDates(List.of(java.time.LocalDate.now().plusDays(1)));
        req.setBasePrice(BigDecimal.ZERO);
        ResponseObject resp = invokeValidateRequest(req);
        assertEquals(HttpStatus.BAD_REQUEST.value(), resp.getStatusCode());
        assertTrue(resp.getMessage().contains("Base price"));
    }

    @Test
    void testValidateRequest_DateInPast() {
        ShowtimeGeneratorRequest req = new ShowtimeGeneratorRequest();
        req.setMovieIds(List.of(1L));
        req.setDates(List.of(java.time.LocalDate.now().minusDays(1)));
        req.setBasePrice(new BigDecimal("10000"));
        ResponseObject resp = invokeValidateRequest(req);
        assertEquals(HttpStatus.BAD_REQUEST.value(), resp.getStatusCode());
        assertTrue(resp.getMessage().contains("past"));
    }

    @Test
    void testValidateRequest_Valid() {
        ShowtimeGeneratorRequest req = new ShowtimeGeneratorRequest();
        req.setMovieIds(List.of(1L));
        req.setDates(List.of(java.time.LocalDate.now().plusDays(1)));
        req.setBasePrice(new BigDecimal("10000"));
        ResponseObject resp = invokeValidateRequest(req);
        assertEquals(HttpStatus.OK.value(), resp.getStatusCode());
    }

    @Test
    void testGenerateShowtimes_RequestInvalid() {
        ShowtimeGeneratorRequest req = new ShowtimeGeneratorRequest();
        req.setMovieIds(null);
        req.setDates(List.of());
        ResponseObject resp = service.generateShowtimes(req);
        assertEquals(HttpStatus.BAD_REQUEST.value(), resp.getStatusCode());
    }

    @Test
    void testGenerateShowtimes_NoValidMovies() {
        ShowtimeGeneratorRequest req = new ShowtimeGeneratorRequest();
        req.setMovieIds(List.of(1L));
        req.setDates(List.of(java.time.LocalDate.now().plusDays(1)));
        when(movieRepository.findAllById(any())).thenReturn(List.of());
        when(cinemaRoomRepository.findAll()).thenReturn(List.of(mock(CinemaRoom.class))); // Sửa lỗi linter
        ResponseObject resp = service.generateShowtimes(req);
        assertEquals(HttpStatus.BAD_REQUEST.value(), resp.getStatusCode());
        assertTrue(resp.getMessage().contains("No valid movies"));
    }

    @Test
    void testGenerateShowtimes_NoCinemaRooms() {
        ShowtimeGeneratorRequest req = new ShowtimeGeneratorRequest();
        req.setMovieIds(List.of(1L));
        req.setDates(List.of(java.time.LocalDate.now().plusDays(1)));
        Movie movie = mock(Movie.class);
        when(movie.isDeleted()).thenReturn(false);
        when(movieRepository.findAllById(any())).thenReturn(List.of(movie));
        when(cinemaRoomRepository.findAll()).thenReturn(List.of());
        ResponseObject resp = service.generateShowtimes(req);
        assertEquals(HttpStatus.BAD_REQUEST.value(), resp.getStatusCode());
        assertTrue(resp.getMessage().contains("No cinema rooms"));
    }

    @Test
    void testGenerateShowtimes_Exception() {
        ShowtimeGeneratorRequest req = new ShowtimeGeneratorRequest();
        req.setMovieIds(List.of(1L));
        req.setDates(List.of(java.time.LocalDate.now().plusDays(1)));
        when(movieRepository.findAllById(any())).thenThrow(new RuntimeException("fail"));
        ResponseObject resp = service.generateShowtimes(req);
        assertEquals(HttpStatus.BAD_REQUEST.value(), resp.getStatusCode());
        assertTrue(resp.getMessage().contains("Error generating showtimes"));
    }

    @Test
    void testGenerateShowtimes_HappyPath_AutoPriceFalse() {
        ShowtimeGeneratorRequest req = new ShowtimeGeneratorRequest();
        req.setMovieIds(List.of(1L));
        req.setDates(List.of(java.time.LocalDate.now().plusDays(1)));
        req.setBasePrice(new BigDecimal("123456"));

        // Movie
        Movie movie = mock(Movie.class);
        when(movie.getMovieId()).thenReturn(1L);
        when(movie.isDeleted()).thenReturn(false);
        when(movie.isTrending()).thenReturn(false);
        when(movie.getTitle()).thenReturn("Test Movie");
        when(movie.getRunningTime()).thenReturn("2h0");
        when(movie.getVersion()).thenReturn(MovieVersion._2D);
        when(movie.getRating()).thenReturn(3.5);
        // Room
        CinemaRoom room = mock(CinemaRoom.class);
        when(room.getCinemaRoomId()).thenReturn(10L);
        when(room.getRoomName()).thenReturn("Room 1");
        // Showtime
        Showtime showtime = mock(Showtime.class);
        when(showtime.getMovie()).thenReturn(movie);
        when(showtime.getCinemaRoom()).thenReturn(room);
        // Seat
        Seat seat = mock(Seat.class);
        when(seat.getType()).thenReturn(com.group5.movietheater.enums.SeatType.NORMAL);
        // Repositories
        when(movieRepository.findAllById(any())).thenReturn(List.of(movie));
        when(cinemaRoomRepository.findAll()).thenReturn(List.of(room));
        when(showtimeRepository.findByMovieMovieIdAndDeletedFalse(anyLong())).thenReturn(List.of());
        when(showtimeRepository.save(any())).thenReturn(showtime);
        when(seatRepository.findByCinemaRoom(any())).thenReturn(List.of(seat));
        when(showtimeDetailRepository.findByDeletedFalseAndStartTimeBetween(any(), any())).thenReturn(List.of());
        when(showtimeDetailRepository.existsByShowtimeAndStartTimeAndEndTime(any(), any(), any())).thenReturn(false);
        when(showtimeDetailRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(showTimeDetailSeatRepository.saveAll(any())).thenReturn(List.of());
        when(showtimeDetailRepository.countByMovieIdAndDates(anyLong(), any())).thenReturn(1);
        when(bookingRepository.countSuccessfulBookingsByMovieId(anyLong(), any())).thenReturn(0);

        ResponseObject resp = service.generateShowtimes(req);
        assertEquals(HttpStatus.OK.value(), resp.getStatusCode());
        assertNotNull(resp.getData());
        assertTrue(resp.getMessage().contains("success"));
    }

    @Test
    void testGenerateShowtimes_HappyPath_AutoPriceTrue_3D_VIP_GoldenHour() {
        ShowtimeGeneratorRequest req = new ShowtimeGeneratorRequest();
        req.setMovieIds(List.of(2L));
        req.setDates(List.of(java.time.LocalDate.now().plusDays(2)));
        req.setBasePrice(null); // autoPrice

        // Movie
        Movie movie = mock(Movie.class);
        when(movie.getMovieId()).thenReturn(2L);
        when(movie.isDeleted()).thenReturn(false);
        when(movie.isTrending()).thenReturn(true);
        when(movie.getTitle()).thenReturn("3D Movie");
        when(movie.getRunningTime()).thenReturn("1h30");
        when(movie.getVersion()).thenReturn(MovieVersion._3D);
        when(movie.getRating()).thenReturn(4.5);
        // Room
        CinemaRoom room = mock(CinemaRoom.class);
        when(room.getCinemaRoomId()).thenReturn(20L);
        when(room.getRoomName()).thenReturn("Room 2");
        // Showtime
        Showtime showtime = mock(Showtime.class);
        when(showtime.getMovie()).thenReturn(movie);
        when(showtime.getCinemaRoom()).thenReturn(room);
        // Seat VIP
        Seat seat = mock(Seat.class);
        when(seat.getType()).thenReturn(com.group5.movietheater.enums.SeatType.VIP);
        // Repositories
        when(movieRepository.findAllById(any())).thenReturn(List.of(movie));
        when(cinemaRoomRepository.findAll()).thenReturn(List.of(room));
        when(showtimeRepository.findByMovieMovieIdAndDeletedFalse(anyLong())).thenReturn(List.of());
        when(showtimeRepository.save(any())).thenReturn(showtime);
        when(seatRepository.findByCinemaRoom(any())).thenReturn(List.of(seat));
        when(showtimeDetailRepository.findByDeletedFalseAndStartTimeBetween(any(), any())).thenReturn(List.of());
        when(showtimeDetailRepository.existsByShowtimeAndStartTimeAndEndTime(any(), any(), any())).thenReturn(false);
        when(showtimeDetailRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(showTimeDetailSeatRepository.saveAll(any())).thenReturn(List.of());
        when(showtimeDetailRepository.countByMovieIdAndDates(anyLong(), any())).thenReturn(1);
        when(bookingRepository.countSuccessfulBookingsByMovieId(anyLong(), any())).thenReturn(10);

        ResponseObject resp = service.generateShowtimes(req);
        assertEquals(HttpStatus.OK.value(), resp.getStatusCode());
        assertNotNull(resp.getData());
        assertTrue(resp.getMessage().contains("success"));
    }

    @Test
    void testCreateShowtimeWithSeats_AlreadyExists() throws Exception {
        // Setup
        Showtime showtime = mock(Showtime.class);
        TimeSlot slot = mock(TimeSlot.class);
        when(showtimeDetailRepository.existsByShowtimeAndStartTimeAndEndTime(any(), any(), any())).thenReturn(true);
        // Gọi private method
        boolean result = invokeCreateShowtimeWithSeats(showtime, slot, new BigDecimal("10000"), new java.util.HashMap<>());
        assertFalse(result);
    }

    @Test
    void testCreateShowtimeWithSeats_Exception() throws Exception {
        Showtime showtime = mock(Showtime.class);
        TimeSlot slot = mock(TimeSlot.class);
        when(showtimeDetailRepository.existsByShowtimeAndStartTimeAndEndTime(any(), any(), any())).thenReturn(false);
        when(seatRepository.findByCinemaRoom(any())).thenThrow(new RuntimeException("fail seat"));
        boolean result = invokeCreateShowtimeWithSeats(showtime, slot, new BigDecimal("10000"), new java.util.HashMap<>());
        assertFalse(result);
    }

    @Test
    void testScheduleSingleShowtime_NoShowtime() throws Exception {
        Movie movie = mock(Movie.class);
        when(showtimeRepository.findByMovieMovieIdAndDeletedFalse(anyLong())).thenReturn(List.of());
        when(cinemaRoomRepository.findAll()).thenReturn(List.of());
        // Gọi private method
        boolean result = invokeScheduleSingleShowtime(movie, List.of(), java.time.LocalDate.now(), new BigDecimal("10000"), false, null, new java.util.HashMap<>());
        assertFalse(result);
    }

    @Test
    void testScheduleForDate_WarningNotEnoughShowtime() throws Exception {
        // Setup
        Movie movie = mock(Movie.class);
        when(movie.getMovieId()).thenReturn(1L);
        when(movie.getTitle()).thenReturn("Movie1");
        com.group5.movietheater.dto.internal.MoviePriority priority = com.group5.movietheater.dto.internal.MoviePriority.builder().movieId(1L).title("Movie1").recommendedShowtimes(2).priorityScore(1.0).preferGoldenHours(false).successfulBookings(0).isTrending(false).build();
        List<Movie> movies = List.of(movie);
        List<CinemaRoom> rooms = List.of(mock(CinemaRoom.class));
        java.time.LocalDate date = java.time.LocalDate.now().plusDays(1);
        java.util.Map<Long, java.util.List<com.group5.movietheater.entity.ShowtimeDetail>> byMovie = new java.util.HashMap<>();
        java.util.Map<Long, java.util.Map<Long, java.util.List<com.group5.movietheater.entity.ShowtimeDetail>>> byMovieAndRoom = new java.util.HashMap<>();
        java.util.List<String> warnings = new java.util.ArrayList<>();
        // Gọi private method
        int result = invokeScheduleForDate(movies, rooms, date, new BigDecimal("10000"), false, java.util.Map.of(1L, priority), byMovie, byMovieAndRoom, warnings);
        assertTrue(warnings.stream().anyMatch(w -> w.contains("minimum")));
    }

    @Test
    void testCountBookings_Exception() throws Exception {
        when(bookingRepository.countSuccessfulBookingsByMovieId(anyLong(), any())).thenThrow(new RuntimeException("fail"));
        int result = invokeCountBookings(1L);
        assertEquals(0, result);
    }

    @Test
    void testHasRoomConflict_TrueAndFalse() throws Exception {
        CinemaRoom room = mock(CinemaRoom.class);
        when(room.getCinemaRoomId()).thenReturn(1L);
        java.time.LocalDateTime start = java.time.LocalDateTime.now();
        java.time.LocalDateTime end = start.plusHours(2);
        // Có conflict
        when(showtimeDetailRepository.findOverlappingShowtimes(anyLong(), any(), any())).thenReturn(List.of(mock(com.group5.movietheater.entity.ShowtimeDetail.class)));
        boolean result1 = invokeHasRoomConflict(1L, start, end);
        assertTrue(result1);
        // Không conflict
        when(showtimeDetailRepository.findOverlappingShowtimes(anyLong(), any(), any())).thenReturn(List.of());
        boolean result2 = invokeHasRoomConflict(1L, start, end);
        assertFalse(result2);
    }

    // --- Reflection helpers for private methods ---
    private BigDecimal invokeCalculateDynamicPrice(LocalDateTime time, boolean is3D) {
        try {
            var m = ShowtimeGeneratorServiceImpl.class.getDeclaredMethod("calculateDynamicPrice", LocalDateTime.class, boolean.class);
            m.setAccessible(true);
            return (BigDecimal) m.invoke(service, time, is3D);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    private int invokeParseDuration(String s) {
        try {
            var m = ShowtimeGeneratorServiceImpl.class.getDeclaredMethod("parseDuration", String.class);
            m.setAccessible(true);
            return (int) m.invoke(service, s);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    private boolean invokeIsGoldenHour(LocalTime t) {
        try {
            var m = ShowtimeGeneratorServiceImpl.class.getDeclaredMethod("isGoldenHour", LocalTime.class);
            m.setAccessible(true);
            return (boolean) m.invoke(service, t);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    private ResponseObject invokeCreateErrorResponse(String msg) {
        try {
            var m = ShowtimeGeneratorServiceImpl.class.getDeclaredMethod("createErrorResponse", String.class);
            m.setAccessible(true);
            return (ResponseObject) m.invoke(service, msg);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // --- Reflection helper for private validateRequest ---
    private ResponseObject invokeValidateRequest(ShowtimeGeneratorRequest req) {
        try {
            var m = ShowtimeGeneratorServiceImpl.class.getDeclaredMethod("validateRequest", ShowtimeGeneratorRequest.class);
            m.setAccessible(true);
            return (ResponseObject) m.invoke(service, req);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // --- Reflection helpers for private methods bổ sung ---
    private boolean invokeCreateShowtimeWithSeats(Showtime showtime, TimeSlot slot, BigDecimal basePrice, java.util.Map<Long, java.util.Map<Long, java.util.List<ShowtimeDetail>>> byMovieAndRoom) throws Exception {
        var m = ShowtimeGeneratorServiceImpl.class.getDeclaredMethod("createShowtimeWithSeats", Showtime.class, TimeSlot.class, BigDecimal.class, java.util.Map.class);
        m.setAccessible(true);
        return (boolean) m.invoke(service, showtime, slot, basePrice, byMovieAndRoom);
    }
    private boolean invokeScheduleSingleShowtime(Movie movie, java.util.List<CinemaRoom> rooms, java.time.LocalDate date, BigDecimal basePrice, boolean autoPrice, com.group5.movietheater.dto.internal.MoviePriority priority, java.util.Map<Long, java.util.Map<Long, java.util.List<ShowtimeDetail>>> byMovieAndRoom) throws Exception {
        var m = ShowtimeGeneratorServiceImpl.class.getDeclaredMethod("scheduleSingleShowtime", Movie.class, java.util.List.class, java.time.LocalDate.class, BigDecimal.class, boolean.class, com.group5.movietheater.dto.internal.MoviePriority.class, java.util.Map.class);
        m.setAccessible(true);
        return (boolean) m.invoke(service, movie, rooms, date, basePrice, autoPrice, priority, byMovieAndRoom);
    }
    private int invokeScheduleForDate(java.util.List<Movie> movies, java.util.List<CinemaRoom> rooms, java.time.LocalDate date, BigDecimal basePrice, boolean autoPrice, java.util.Map<Long, com.group5.movietheater.dto.internal.MoviePriority> priorities, java.util.Map<Long, java.util.List<ShowtimeDetail>> byMovie, java.util.Map<Long, java.util.Map<Long, java.util.List<ShowtimeDetail>>> byMovieAndRoom, java.util.List<String> warnings) throws Exception {
        var m = ShowtimeGeneratorServiceImpl.class.getDeclaredMethod("scheduleForDate", java.util.List.class, java.util.List.class, java.time.LocalDate.class, BigDecimal.class, boolean.class, java.util.Map.class, java.util.Map.class, java.util.Map.class, java.util.List.class);
        m.setAccessible(true);
        return (int) m.invoke(service, movies, rooms, date, basePrice, autoPrice, priorities, byMovie, byMovieAndRoom, warnings);
    }
    private int invokeCountBookings(Long movieId) throws Exception {
        var m = ShowtimeGeneratorServiceImpl.class.getDeclaredMethod("countBookings", Long.class);
        m.setAccessible(true);
        return (int) m.invoke(service, movieId);
    }
    private boolean invokeHasRoomConflict(Long roomId, java.time.LocalDateTime start, java.time.LocalDateTime end) throws Exception {
        var m = ShowtimeGeneratorServiceImpl.class.getDeclaredMethod("hasRoomConflict", Long.class, java.time.LocalDateTime.class, java.time.LocalDateTime.class);
        m.setAccessible(true);
        return (boolean) m.invoke(service, roomId, start, end);
    }
}
