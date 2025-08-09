package com.group5.movietheater.serviceimpl;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.ApplicationEventPublisher;

import com.group5.movietheater.dto.response.MovieShowtimeResponse;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.dto.response.SeatLayoutResponse;
import com.group5.movietheater.dto.response.ShowtimeDetailResponse;
import com.group5.movietheater.dto.response.TimeWithShowtimeId;
import com.group5.movietheater.entity.Seat;
import com.group5.movietheater.entity.ShowTimeDetailSeat;
import com.group5.movietheater.entity.Showtime;
import com.group5.movietheater.entity.ShowtimeDetail;
import com.group5.movietheater.event.ShowtimeModifiedEvent;
import com.group5.movietheater.repository.SeatRepository;
import com.group5.movietheater.repository.ShowTimeDetailSeatRepository;
import com.group5.movietheater.repository.ShowtimeDetailRepository;
import com.group5.movietheater.repository.ShowtimeRepository;
import com.group5.movietheater.repository.TicketRepository;
import com.group5.movietheater.repository.MovieRepository;
import com.group5.movietheater.repository.CinemaRoomRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.group5.movietheater.dto.request.ShowtimeDetailRequest;


import com.group5.movietheater.enums.MovieVersion;
import com.group5.movietheater.enums.SeatStatus;
import com.group5.movietheater.enums.SeatType;
import com.group5.movietheater.exception.exceptions.NotFoundException;
import com.group5.movietheater.service.ShowtimeDetailService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ShowtimeDetailServiceImpl implements ShowtimeDetailService {

    // Fix: Extract time literals as constants
    private static final int NOON_HOUR = 12;
    private static final int EVENING_START_HOUR = 17;

    // Pricing constants for better maintainability
    private static final BigDecimal WEEKDAY_MORNING_PRICE = BigDecimal.valueOf(70_000);
    private static final BigDecimal WEEKDAY_AFTERNOON_PRICE = BigDecimal.valueOf(85_000);
    private static final BigDecimal WEDNESDAY_PRICE = BigDecimal.valueOf(75_000);
    private static final BigDecimal WEEKEND_MORNING_PRICE = BigDecimal.valueOf(100_000);
    private static final BigDecimal WEEKEND_AFTERNOON_PRICE = BigDecimal.valueOf(105_000);
    private static final BigDecimal WEEKEND_EVENING_PRICE = BigDecimal.valueOf(110_000);
    private static final BigDecimal WEEKDAY_3D_SURCHARGE = BigDecimal.valueOf(30_000);
    private static final BigDecimal WEEKEND_3D_SURCHARGE = BigDecimal.valueOf(50_000);
    private static final BigDecimal VIP_SEAT_SURCHARGE = new BigDecimal("10000");

    private final ShowtimeDetailRepository showtimeDetailRepository;
    private final ShowtimeRepository showtimeRepository;
    private final SeatRepository seatRepository;
    private final ShowTimeDetailSeatRepository showTimeDetailSeatRepository;
    private final TicketRepository ticketRepository;
    private final MovieRepository movieRepository;
    private final CinemaRoomRepository cinemaRoomRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    @Override
    public ResponseObject createShowtimeDetail(ShowtimeDetailRequest request, Long showTimeID) {
        try {
            LocalDateTime now = LocalDateTime.now();
            final int CLEANING_BUFFER_MINUTES = 15;

            // 1. Validate start time
            if (request.getStartTime().isBefore(now)) {
                return ResponseObject.builder()
                        .statusCode(HttpStatus.BAD_REQUEST.value())
                        .message("Start time cannot be in the past")
                        .build();
            }

            if (request.getStartTime().isAfter(now.plusWeeks(1))) {
                return ResponseObject.builder()
                        .statusCode(HttpStatus.BAD_REQUEST.value())
                        .message("Start time cannot be more than 1 week in the future")
                        .build();
            }

            // 2. Validate showtime exists and not deleted
            Showtime showtime = showtimeRepository
                    .findById(showTimeID)
                    .orElseThrow(() -> new RuntimeException("Showtime not found with ID: " + showTimeID));

            if (showtime.isDeleted()) {
                return ResponseObject.builder()
                        .statusCode(HttpStatus.BAD_REQUEST.value())
                        .message("Cannot create showtime detail for deleted showtime")
                        .build();
            }

            // 3. Calculate base price if null
            BigDecimal basePrice = request.getBasePrice();
            if (basePrice == null) {
                basePrice = calculateDynamicPrice(
                        request.getStartTime(), showtime.getMovie().getVersion() == MovieVersion._3D);
            }

            // 4. Calculate end time
            LocalDateTime endTime =
                    calculateEndTime(request.getStartTime(), showtime.getMovie().getRunningTime());

            // 5. Check for same movie at same time in ANY room
            boolean sameMovieSameTimeExists =
                    showtimeDetailRepository.existsByShowtimeMovieMovieIdAndStartTimeAndEndTimeAndDeletedFalse(
                            showtime.getMovie().getMovieId(), request.getStartTime(), endTime);

            if (sameMovieSameTimeExists) {
                return ResponseObject.builder()
                        .statusCode(HttpStatus.CONFLICT.value())
                        .message("This movie is already scheduled at the same time in another room")
                        .build();
            }

            // 6. Check for overlapping showtimes in same room with buffer time
            LocalDateTime startTimeWithBuffer = request.getStartTime().minusMinutes(CLEANING_BUFFER_MINUTES);
            LocalDateTime endTimeWithBuffer = endTime.plusMinutes(CLEANING_BUFFER_MINUTES);

            List<ShowtimeDetail> overlapping = showtimeDetailRepository.findOverlappingShowtimesWithBuffer(
                    showtime.getCinemaRoom().getCinemaRoomId(), startTimeWithBuffer, endTimeWithBuffer);

            if (!overlapping.isEmpty()) {
                ShowtimeDetail lastShowtime = overlapping.get(overlapping.size() - 1);
                LocalDateTime suggestedStartTime = lastShowtime.getEndTime().plusMinutes(CLEANING_BUFFER_MINUTES);
                LocalDateTime suggestedEndTime =
                        calculateEndTime(suggestedStartTime, showtime.getMovie().getRunningTime());

                return ResponseObject.builder()
                        .statusCode(HttpStatus.CONFLICT.value())
                        .message(
                                "Room is occupied during this time period. Suggested start time: " + suggestedStartTime)
                        .data(Map.of(
                                "suggestedStartTime", suggestedStartTime,
                                "suggestedEndTime", suggestedEndTime))
                        .build();
            }

            // 7. Get total seats in the cinema room
            List<Seat> roomSeats = seatRepository.findByCinemaRoom(showtime.getCinemaRoom());
            Integer totalSeats = roomSeats.size();

            // 8. Create ShowtimeDetail
            ShowtimeDetail showtimeDetail = ShowtimeDetail.builder()
                    .showtime(showtime)
                    .basePrice(basePrice)
                    .startTime(request.getStartTime())
                    .endTime(endTime)
                    .availableSeats(totalSeats)
                    .deleted(false)
                    .build();

            showtimeDetail = showtimeDetailRepository.save(showtimeDetail);

            // 9. Create seat assignments
            createShowTimeDetailSeats(showtimeDetail, roomSeats);

            // 10. Publish cache invalidation event
            eventPublisher.publishEvent(new ShowtimeModifiedEvent(
                showtime.getMovie().getMovieId(), 
                showtimeDetail.getShowtimeDetailId(), 
                "CREATE"
            ));

            // 11. Create response
            ShowtimeDetailResponse response = mapToShowtimeDetailResponse(showtimeDetail);

            return ResponseObject.builder()
                    .statusCode(HttpStatus.CREATED.value())
                    .message("Showtime detail created successfully")
                    .data(response)
                    .build();

        } catch (Exception e) {
            return ResponseObject.builder()
                    .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
                    .message("Error creating showtime detail: " + e.getMessage())
                    .build();
        }
    }

    private BigDecimal calculateDynamicPrice(LocalDateTime startTime, boolean is3D) {
        DayOfWeek dayOfWeek = startTime.getDayOfWeek();
        int hour = startTime.getHour();
        BigDecimal basePrice;

        if (dayOfWeek == DayOfWeek.MONDAY || dayOfWeek == DayOfWeek.TUESDAY || dayOfWeek == DayOfWeek.THURSDAY) {
            // Fix 1: Replace literal 12 with constant
            if (hour < NOON_HOUR) { // Trước 12h
                basePrice = WEEKDAY_MORNING_PRICE;
            } else { // Sau 12h
                basePrice = WEEKDAY_AFTERNOON_PRICE;
            }
        } else if (dayOfWeek == DayOfWeek.WEDNESDAY) {
            basePrice = WEDNESDAY_PRICE;
        } else { // Thứ 6/7/CN/lễ
            // Fix 2 & 3: Replace literals 12 and 17 with constants
            if (hour < NOON_HOUR) { // Trước 12h
                basePrice = WEEKEND_MORNING_PRICE;
            } else if (hour < EVENING_START_HOUR) { // Chiều
                basePrice = WEEKEND_AFTERNOON_PRICE;
            } else { // Tối (sau 17h)
                basePrice = WEEKEND_EVENING_PRICE;
            }
        }

        if (is3D) {
            if (dayOfWeek == DayOfWeek.FRIDAY || dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY) {
                basePrice = basePrice.add(WEEKEND_3D_SURCHARGE);
            } else {
                basePrice = basePrice.add(WEEKDAY_3D_SURCHARGE);
            }
        }

        return basePrice;
    }

    private void createShowTimeDetailSeats(ShowtimeDetail showtimeDetail, List<Seat> seats) {
        List<ShowTimeDetailSeat> detailSeats = seats.stream()
                .map(seat -> {
                    BigDecimal seatPrice = showtimeDetail.getBasePrice();
                    // Add VIP surcharge if needed
                    if (seat.getType() == SeatType.VIP) {
                        seatPrice = seatPrice.add(VIP_SEAT_SURCHARGE);
                    }

                    return ShowTimeDetailSeat.builder()
                            .showtimeDetail(showtimeDetail)
                            .seat(seat)
                            .seatStatus(SeatStatus.AVAILABLE)
                            .price(seatPrice)
                            .build();
                })
                .collect(Collectors.toList());

        showTimeDetailSeatRepository.saveAll(detailSeats);
    }

    @Override
    public ResponseObject getShowtimeDetailById(Long id) {
        try {

            ShowtimeDetail showtimeDetail =
                    showtimeDetailRepository.findById(id).orElse(null);

            if (showtimeDetail == null || showtimeDetail.isDeleted()) {
                return ResponseObject.builder()
                        .statusCode(HttpStatus.NOT_FOUND.value())
                        .message("Showtime detail not found")
                        .build();
            }

            ShowtimeDetailResponse response = mapToShowtimeDetailResponse(showtimeDetail);

            return ResponseObject.builder()
                    .statusCode(HttpStatus.OK.value())
                    .message("Showtime detail retrieved successfully")
                    .data(response)
                    .build();

        } catch (Exception e) {
            return ResponseObject.builder()
                    .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
                    .message("Error retrieving showtime detail: " + e.getMessage())
                    .build();
        }
    }

    @Transactional
    @Override
    public ResponseObject deleteShowtimeDetail(Long id) {
        try {
            ShowtimeDetail showtimeDetail = showtimeDetailRepository
                    .findById(id)
                    .orElseThrow(() -> new RuntimeException("Showtime detail not found with ID: " + id));

            // NEW: Check for future bookings
            if (showtimeDetail.getEndTime().isAfter(LocalDateTime.now())
                    && !ticketRepository.findByShowtimeDetail(showtimeDetail).isEmpty()) {
                return ResponseObject.builder()
                        .statusCode(HttpStatus.CONFLICT.value())
                        .message("Cannot delete showtime detail with future bookings")
                        .build();
            }

            showtimeDetail.setDeleted(true);
            showtimeDetailRepository.save(showtimeDetail);

            // Publish cache invalidation event
            eventPublisher.publishEvent(new ShowtimeModifiedEvent(
                showtimeDetail.getShowtime().getMovie().getMovieId(),
                showtimeDetail.getShowtimeDetailId(),
                "DELETE"
            ));

            return ResponseObject.builder()
                    .statusCode(HttpStatus.OK.value())
                    .message("Showtime detail deleted successfully")
                    .build();

        } catch (Exception e) {
            return ResponseObject.builder()
                    .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
                    .message("Error deleting showtime detail: " + e.getMessage())
                    .build();
        }
    }

    @Override
    public ResponseObject getSeatsForShowtimeDetail(Long id) {
        try {
            ShowtimeDetail showtimeDetail = showtimeDetailRepository
                    .findById(id)
                    .orElseThrow(() -> new RuntimeException("Showtime detail not found with ID: " + id));

            if (showtimeDetail.isDeleted()) {
                return ResponseObject.builder()
                        .statusCode(HttpStatus.NOT_FOUND.value())
                        .message("Showtime detail not found")
                        .build();
            }

            List<ShowTimeDetailSeat> detailSeats =
                    showTimeDetailSeatRepository.findByShowtimeDetailShowtimeDetailId(id);

            SeatLayoutResponse seatLayout = createSeatLayoutResponse(showtimeDetail, detailSeats);

            return ResponseObject.builder()
                    .statusCode(HttpStatus.OK.value())
                    .message("Seats retrieved successfully")
                    .data(seatLayout)
                    .build();

        } catch (Exception e) {
            return ResponseObject.builder()
                    .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
                    .message("Error retrieving seats: " + e.getMessage())
                    .build();
        }
    }

    private LocalDateTime calculateEndTime(LocalDateTime startTime, String runningTime) {
        // Parse running time (assuming format like "120 minutes" or "2h 30m")
        int minutes = parseRunningTimeToMinutes(runningTime);
        return startTime.plusMinutes(minutes);
    }

    private int parseRunningTimeToMinutes(String runningTime) {
        // Simple parsing - you might want to make this more robust
        try {
            if (runningTime.contains("minutes")) {
                return Integer.parseInt(runningTime.replaceAll("[^0-9]", ""));
            } else if (runningTime.contains("h")) {
                String[] parts = runningTime.split("h");
                int hours = Integer.parseInt(parts[0].trim());
                int minutes = 0;
                if (parts.length > 1 && parts[1].contains("m")) {
                    minutes = Integer.parseInt(parts[1].replaceAll("[^0-9]", ""));
                }
                return hours * 60 + minutes;
            } else {
                // Assume it's just minutes
                return Integer.parseInt(runningTime.replaceAll("[^0-9]", ""));
            }
        } catch (Exception e) {
            // Default to 120 minutes if parsing fails
            return 120;
        }
    }

    private ShowtimeDetailResponse mapToShowtimeDetailResponse(ShowtimeDetail showtimeDetail) {
        return new ShowtimeDetailResponse(
                showtimeDetail.getShowtimeDetailId(),
                showtimeDetail.getShowtime().getShowTimeId(),
                showtimeDetail.getShowtime().getCinemaRoom().getCinemaRoomId(),
                showtimeDetail.getShowtime().getMovie().getMovieId(),
                showtimeDetail.getBasePrice(),
                showtimeDetail.getStartTime(),
                showtimeDetail.getEndTime(),
                showtimeDetail.getAvailableSeats(),
                showtimeDetail.getShowtime().getMovie().getTitle(),
                showtimeDetail.getShowtime().getCinemaRoom().getRoomName());
    }

    private SeatLayoutResponse createSeatLayoutResponse(
            ShowtimeDetail showtimeDetail, List<ShowTimeDetailSeat> detailSeats) {
        SeatLayoutResponse response = new SeatLayoutResponse();
        response.setShowtimeDetailId(showtimeDetail.getShowtimeDetailId());
        response.setMovieTitle(showtimeDetail.getShowtime().getMovie().getTitle());
        response.setCinemaRoomName(showtimeDetail.getShowtime().getCinemaRoom().getRoomName());
        response.setSeatHang(showtimeDetail.getShowtime().getCinemaRoom().getSeatHang());
        response.setSeatCot(showtimeDetail.getShowtime().getCinemaRoom().getSeatCot());

        List<SeatLayoutResponse.SeatInfo> seatInfos = detailSeats.stream()
                .map(detailSeat -> {
                    Seat seat = detailSeat.getSeat();
                    // Use the stored price from ShowTimeDetailSeat instead of calculating
                    return new SeatLayoutResponse.SeatInfo(
                            seat.getId(),
                            detailSeat.getShowTimeDetailSeatId(),
                            seat.getSeatNumber(),
                            seat.getType(),
                            detailSeat.getSeatStatus(),
                            detailSeat.getPrice()
                    );
                })
                .collect(Collectors.toList());

        response.setSeats(seatInfos);
        return response;
    }

    @Override
    @Cacheable(value = "showtimes:dates", key = "#movieId")
    public ResponseObject getUpcomingShowDates(Long movieId) {
        movieRepository
                .findByMovieIdAndDeletedIsFalse(movieId)
                .orElseThrow(() -> new NotFoundException("Movie not found or has been deleted"));

        LocalDateTime now = LocalDateTime.now();

        List<LocalDate> dates = showtimeDetailRepository.findByShowtime_Movie_MovieIdAndDeletedFalse(movieId).stream()
                .filter(detail -> !detail.isDeleted() && detail.getStartTime().isAfter(now))
                .map(detail -> detail.getStartTime().toLocalDate())
                .distinct()
                .sorted()
                .toList();

        if (dates.isEmpty()) {
            throw new NotFoundException("No upcoming show dates found for this movie");
        }

        return new ResponseObject(HttpStatus.OK.value(), "Upcoming show dates fetched successfully", dates);
    }

    @Override
    @Cacheable(value = "showtimes:movie", key = "#movieId")
    public ResponseObject getShowtimeByMovieId(Long movieId) {
        movieRepository
                .findByMovieIdAndDeletedIsFalse(movieId)
                .orElseThrow(() -> new NotFoundException("Movie not found or has been deleted"));

        LocalDateTime now = LocalDateTime.now();

        List<ShowtimeDetail> details =
                showtimeDetailRepository.findByShowtime_Movie_MovieIdAndDeletedFalse(movieId).stream()
                        .filter(detail ->
                                !detail.isDeleted() && detail.getStartTime().isAfter(now))
                        .toList();

        if (details.isEmpty()) {
            throw new NotFoundException("No showtimes found for selected date");
        }

        // Nhóm theo ngày và giữ list time + showtimeId
        Map<LocalDate, List<TimeWithShowtimeId>> grouped = details.stream()
                .collect(Collectors.groupingBy(
                        detail -> detail.getStartTime().toLocalDate(),
                        Collectors.mapping(
                                detail -> new TimeWithShowtimeId(
                                        detail.getStartTime().toLocalTime().toString(),
                                        detail.getShowtimeDetailId()
                                ),
                                Collectors.toList())));

        List<MovieShowtimeResponse> response = grouped.entrySet().stream()
                .map(entry -> new MovieShowtimeResponse(
                        entry.getKey(),
                        entry.getValue().stream()
                                .sorted(Comparator.comparing(TimeWithShowtimeId::getTime))
                                .toList()))
                .sorted(Comparator.comparing(MovieShowtimeResponse::getDate))
                .toList();

        return new ResponseObject(
                HttpStatus.OK.value(), "Showtimes for selected date retrieved successfully", response);
    }

    @Override
    public ResponseObject getAllShowtimeDetails() {
        try {
            List<ShowtimeDetail> showtimeDetails = showtimeDetailRepository.findByDeletedFalse();
            List<ShowtimeDetailResponse> responses = showtimeDetails.stream()
                    .map(this::mapToShowtimeDetailResponse)
                    .collect(Collectors.toList());

            return ResponseObject.builder()
                    .statusCode(HttpStatus.OK.value())
                    .message("All showtime details retrieved successfully")
                    .data(responses)
                    .build();
        } catch (Exception e) {
            return ResponseObject.builder()
                    .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
                    .message("Error retrieving showtime details: " + e.getMessage())
                    .build();
        }
    }

    @Override
    public ResponseObject getShowtimeDetailsByMovieId(Long movieId) {
        try {
            List<ShowtimeDetail> showtimeDetails =
                    showtimeDetailRepository.findByShowtimeMovieMovieIdAndDeletedFalse(movieId);

            List<ShowtimeDetailResponse> responses = showtimeDetails.stream()
                    .map(this::mapToShowtimeDetailResponse)
                    .collect(Collectors.toList());

            return ResponseObject.builder()
                    .statusCode(HttpStatus.OK.value())
                    .message("Showtime details for movie retrieved successfully")
                    .data(responses)
                    .build();
        } catch (Exception e) {
            return ResponseObject.builder()
                    .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
                    .message("Error retrieving showtime details for movie: " + e.getMessage())
                    .build();
        }
    }

    @Override
    public ResponseObject getShowtimeDetailsByCinemaRoomId(Long cinemaRoomId) {
        try {
            List<ShowtimeDetail> showtimeDetails =
                    showtimeDetailRepository.findByShowtimeCinemaRoomCinemaRoomIdAndDeletedFalse(cinemaRoomId);

            List<ShowtimeDetailResponse> responses = showtimeDetails.stream()
                    .map(this::mapToShowtimeDetailResponse)
                    .collect(Collectors.toList());

            return ResponseObject.builder()
                    .statusCode(HttpStatus.OK.value())
                    .message("Showtime details for cinema room retrieved successfully")
                    .data(responses)
                    .build();
        } catch (Exception e) {
            return ResponseObject.builder()
                    .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
                    .message("Error retrieving showtime details for cinema room: " + e.getMessage())
                    .build();
        }
    }

    @Override
    public ResponseObject getShowtimeDetailsByDate(LocalDate date) {
        try {
            // Calculate start and end of the day
            LocalDateTime startOfDay = date.atStartOfDay();
            LocalDateTime endOfDay = date.atTime(23, 59, 59);

            List<ShowtimeDetail> showtimeDetails =
                    showtimeDetailRepository.findByDeletedFalseAndStartTimeBetween(startOfDay, endOfDay);

            if (showtimeDetails.isEmpty()) {
                return ResponseObject.builder()
                        .statusCode(HttpStatus.NOT_FOUND.value())
                        .message("No showtimes found for selected date")
                        .build();
            }

            List<ShowtimeDetailResponse> responses = showtimeDetails.stream()
                    .map(this::mapToShowtimeDetailResponse)
                    .collect(Collectors.toList());

            return ResponseObject.builder()
                    .statusCode(HttpStatus.OK.value())
                    .message("Showtime details for date retrieved successfully")
                    .data(responses)
                    .build();
        } catch (Exception e) {
            return ResponseObject.builder()
                    .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
                    .message("Error retrieving showtime details: " + e.getMessage())
                    .build();
        }
    }

    @Override
    public ResponseObject getShowtimeDetailsByRoomAndDate(Long cinemaRoomId, LocalDate date) {
        try {

            cinemaRoomRepository
                    .findById(cinemaRoomId)
                    .orElseThrow(() -> new NotFoundException("Cinema room not found"));

            // Tính khoảng thời gian trong ngày (00:00:00 - 23:59:59)
            LocalDateTime startOfDay = date.atStartOfDay();
            LocalDateTime endOfDay = date.atTime(23, 59, 59);

            List<ShowtimeDetail> showtimeDetails =
                    showtimeDetailRepository.findByShowtimeCinemaRoomCinemaRoomIdAndStartTimeBetweenAndDeletedFalse(
                            cinemaRoomId, startOfDay, endOfDay);

            if (showtimeDetails.isEmpty()) {
                return ResponseObject.builder()
                        .statusCode(HttpStatus.NOT_FOUND.value())
                        .message("No showtimes found for the selected room and date")
                        .build();
            }

            List<ShowtimeDetailResponse> responses = showtimeDetails.stream()
                    .map(this::mapToShowtimeDetailResponse)
                    .collect(Collectors.toList());

            return ResponseObject.builder()
                    .statusCode(HttpStatus.OK.value())
                    .message("Showtime details retrieved successfully")
                    .data(responses)
                    .build();

        } catch (Exception e) {
            return ResponseObject.builder()
                    .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
                    .message("Error retrieving showtime details: " + e.getMessage())
                    .build();
        }
    }
}