package com.group5.movietheater.serviceimpl;

import java.time.LocalDateTime;
import java.util.*;
import java.util.Locale;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.group5.movietheater.dto.request.CinemaRoomRequest;
import com.group5.movietheater.dto.response.CinemaRoomResponse;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.dto.response.SeatResponse;
import com.group5.movietheater.entity.CinemaRoom;
import com.group5.movietheater.entity.Seat;
import com.group5.movietheater.entity.ShowtimeDetail;
import com.group5.movietheater.enums.ScreenType;
import com.group5.movietheater.enums.SeatStatus;
import com.group5.movietheater.enums.SeatType;
import com.group5.movietheater.exception.exceptions.BadRequestException;
import com.group5.movietheater.mapper.CinemaRoomMapper;
import com.group5.movietheater.repository.CinemaRoomRepository;
import com.group5.movietheater.repository.ShowtimeDetailRepository;
import com.group5.movietheater.service.CinemaRoomService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CinemaRoomServiceImpl implements CinemaRoomService {

    // Constants to avoid literals in conditions
    private static final int MAX_ROOM_NAME_LENGTH = 50;
    private static final int MIN_SEAT_DIMENSION = 1;
    private static final int MAX_SEAT_HANG = 26; // Maximum rows (A-Z)
    private static final int MAX_SEAT_COT = 50;  // Maximum columns
    private static final int VIP_ROW_THRESHOLD = 2; // Last 2 rows are VIP

    // String constants
    private static final String SEAT_HANG_FIELD = "seatHang";
    private static final String SEAT_COT_FIELD = "seatCot";

    private final CinemaRoomRepository cinemaRoomRepository;
    private final ShowtimeDetailRepository showtimeDetailRepository;

    private ResponseEntity<ResponseObject> buildErrorResponse(HttpStatus status, String message, List<String> errors) {
        String errorMessage = message;
        if (errors != null && !errors.isEmpty()) {
            errorMessage += ": " + String.join("; ", errors);
        }
        return ResponseEntity.status(status).body(new ResponseObject(status.value(), errorMessage, null));
    }

    // Main validation method
    private List<String> validateCinemaRoomRequest(CinemaRoomRequest request) {
        List<String> errors = new ArrayList<>();

        if (request == null) {
            errors.add("Request body cannot be null");
            return errors;
        }

        // Validate roomName - Fix: Use StringUtils.hasText instead of trim().isEmpty()
        if (!StringUtils.hasText(request.getRoomName())) {
            errors.add("Room name is required");
        } else if (request.getRoomName().length() > MAX_ROOM_NAME_LENGTH) { // Fix: Use constant
            errors.add("Room name cannot exceed " + MAX_ROOM_NAME_LENGTH + " characters");
        }

        // Validate seat dimensions
        validateSeatDimension(request.getSeatHang(), SEAT_HANG_FIELD, errors);
        validateSeatDimension(request.getSeatCot(), SEAT_COT_FIELD, errors);

        // Validate screenType - Fix: Use StringUtils.hasText and Locale.ROOT
        if (!StringUtils.hasText(request.getScreenType())) {
            errors.add("Screen type is required");
        } else {
            try {
                ScreenType.valueOf(request.getScreenType().toUpperCase(Locale.ROOT)); // Fix: Use Locale.ROOT
            } catch (IllegalArgumentException e) {
                errors.add("Invalid screen type. Valid types are: " + Arrays.toString(ScreenType.values()));
            }
        }

        return errors;
    }

    private void validateSeatDimension(String dimension, String fieldName, List<String> errors) {
        // Fix: Use StringUtils.hasText instead of trim().isEmpty()
        if (!StringUtils.hasText(dimension)) {
            errors.add(fieldName + " is required");
            return;
        }

        try {
            int value = Integer.parseInt(dimension.trim());
            if (value < MIN_SEAT_DIMENSION) { // Fix: Use constant
                errors.add(fieldName + " must be at least " + MIN_SEAT_DIMENSION);
            }
            // Fix: Use equals() with string literal first and constants
            if (SEAT_HANG_FIELD.equals(fieldName) && value > MAX_SEAT_HANG) {
                errors.add("Maximum " + MAX_SEAT_HANG + " rows (A-Z) allowed for seatHang");
            }
            if (SEAT_COT_FIELD.equals(fieldName) && value > MAX_SEAT_COT) {
                errors.add("Maximum " + MAX_SEAT_COT + " columns allowed for seatCot");
            }
        } catch (NumberFormatException e) {
            errors.add(fieldName + " must be a valid integer number");
        }
    }

    // Fix: Add @Override annotation
    @Override
    public ResponseEntity<ResponseObject> getAllCinemaRooms() {
        try {
            List<CinemaRoomResponse> responses = cinemaRoomRepository.findAll().stream()
                    .map(CinemaRoomMapper::toCinemaRoomResponse)
                    .toList();

            return ResponseEntity.ok(
                    new ResponseObject(HttpStatus.OK.value(), "Successfully retrieved all cinema rooms", responses));
        } catch (Exception e) {
            return buildErrorResponse(
                    HttpStatus.INTERNAL_SERVER_ERROR, "Failed to retrieve cinema rooms", List.of(e.getMessage()));
        }
    }

    // Fix: Add @Override annotation
    @Override
    public ResponseEntity<ResponseObject> createCinemaRoom(CinemaRoomRequest request) {
        List<String> errors = validateCinemaRoomRequest(request);
        if (!errors.isEmpty()) {
            return buildErrorResponse(HttpStatus.BAD_REQUEST, "Invalid cinema room data", errors);
        }

        try {
            // Check for duplicate room name during creation
            if (cinemaRoomRepository
                    .findByRoomName(request.getRoomName().trim())
                    .isPresent()) {
                return buildErrorResponse(
                        HttpStatus.CONFLICT,
                        "Failed to create cinema room",
                        List.of("Room name '" + request.getRoomName().trim() + "' already exists"));
            }

            int seatHang = Integer.parseInt(request.getSeatHang().trim());
            int seatCot = Integer.parseInt(request.getSeatCot().trim());
            // Fix: Use Locale.ROOT for case conversion
            ScreenType screenType = ScreenType.valueOf(request.getScreenType().toUpperCase(Locale.ROOT));

            CinemaRoom newRoom = CinemaRoom.builder()
                    .roomName(request.getRoomName().trim())
                    .seatHang(request.getSeatHang().trim())
                    .seatCot(request.getSeatCot().trim())
                    .screenType(screenType)
                    .build();

            List<Seat> seats = generateSeats(newRoom, seatHang, seatCot);
            newRoom.setSeats(seats);

            CinemaRoom savedRoom = cinemaRoomRepository.save(newRoom);
            CinemaRoomResponse response = CinemaRoomMapper.toCinemaRoomResponse(savedRoom);

            return ResponseEntity.ok(
                    new ResponseObject(HttpStatus.OK.value(), "Cinema room created successfully", response));
        } catch (Exception e) {
            return buildErrorResponse(
                    HttpStatus.INTERNAL_SERVER_ERROR, "Failed to create cinema room", List.of(e.getMessage()));
        }
    }

    private List<Seat> generateSeats(CinemaRoom room, int rows, int cols) {
        List<Seat> seats = new ArrayList<>();
        for (int row = 1; row <= rows; row++) {
            for (int col = 1; col <= cols; col++) {
                String rowChar = String.valueOf((char) ('A' + row - 1));
                String seatNumber = rowChar + col;
                // Example: last two rows are VIP. Use constant instead of literal
                SeatType seatType = row > rows - VIP_ROW_THRESHOLD ? SeatType.VIP : SeatType.NORMAL;

                seats.add(Seat.builder()
                        .cinemaRoom(room)
                        .seatNumber(seatNumber)
                        .type(seatType)
                        .build());
            }
        }
        return seats;
    }

    @Override
    public ResponseEntity<ResponseObject> getCinemaRoomById(Long id) {
        if (id == null) {
            return buildErrorResponse(
                    HttpStatus.BAD_REQUEST, "Invalid request", List.of("Cinema room ID cannot be null"));
        }

        try {
            return cinemaRoomRepository
                    .findById(id)
                    .map(room -> ResponseEntity.ok(new ResponseObject(
                            HttpStatus.OK.value(),
                            "Successfully retrieved cinema room",
                            CinemaRoomMapper.toCinemaRoomResponse(room))))
                    .orElseGet(() -> buildErrorResponse(
                            HttpStatus.NOT_FOUND,
                            "Cinema room not found",
                            List.of("No cinema room found with ID: " + id)));
        } catch (Exception e) {
            return buildErrorResponse(
                    HttpStatus.INTERNAL_SERVER_ERROR, "Failed to retrieve cinema room", List.of(e.getMessage()));
        }
    }

    @Override
    public ResponseEntity<ResponseObject> getCinemaRoomPageCount(int size) {
        if (size <= 0) {
            return ResponseEntity.badRequest()
                    .body(new ResponseObject(HttpStatus.BAD_REQUEST.value(), "Size must be greater than 0", null));
        }

        long totalCinemaRooms = cinemaRoomRepository.count();
        int totalPages = (int) Math.ceil((double) totalCinemaRooms / size);

        return ResponseEntity.ok(new ResponseObject(HttpStatus.OK.value(), "Total pages for cinema rooms", totalPages));
    }

    @Override
    @Transactional // Đảm bảo hoạt động trong một giao dịch (quan trọng!)
    public ResponseEntity<ResponseObject> updateCinemaRoom(Long id, CinemaRoomRequest request) {
        if (id == null) {
            return buildErrorResponse(
                    HttpStatus.BAD_REQUEST, "Invalid request", List.of("Cinema room ID cannot be null"));
        }

        List<String> errors = validateCinemaRoomRequest(request);
        errors.removeIf(e -> e.contains("Room name already exists"));

        if (!errors.isEmpty()) {
            return buildErrorResponse(HttpStatus.BAD_REQUEST, "Invalid cinema room data", errors);
        }

        try {
            CinemaRoom existingRoom = cinemaRoomRepository
                    .findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Cinema room not found with ID: " + id));

            Optional<CinemaRoom> roomWithSameName =
                    cinemaRoomRepository.findByRoomName(request.getRoomName().trim());
            if (roomWithSameName.isPresent()
                    && !roomWithSameName.get().getCinemaRoomId().equals(id)) {
                return buildErrorResponse(
                        HttpStatus.CONFLICT,
                        "Invalid cinema room data",
                        List.of("Room name '" + request.getRoomName().trim() + "' already exists for another room"));
            }

            if (hasBookedSeatsForFutureShowtimes(id)) {
                return buildErrorResponse(
                        HttpStatus.CONFLICT,
                        "Cannot update cinema room",
                        List.of(
                                "There are booked seats for future showtimes. Please cancel them or wait until showtimes pass."));
            }

            existingRoom.setRoomName(request.getRoomName().trim());
            // Fix: Use Locale.ROOT for case conversion
            existingRoom.setScreenType(
                    ScreenType.valueOf(request.getScreenType().toUpperCase(Locale.ROOT)));

            boolean seatDimensionsChanged = !existingRoom
                    .getSeatHang()
                    .equals(request.getSeatHang().trim())
                    || !existingRoom.getSeatCot().equals(request.getSeatCot().trim());

            if (seatDimensionsChanged) {
                existingRoom.setSeatHang(request.getSeatHang().trim());
                existingRoom.setSeatCot(request.getSeatCot().trim());

                int newSeatHang = Integer.parseInt(request.getSeatHang().trim());
                int newSeatCot = Integer.parseInt(request.getSeatCot().trim());

                List<Seat> newSeats = generateSeats(existingRoom, newSeatHang, newSeatCot);

                // ---- PHẦN SỬA LỖI QUAN TRỌNG ----
                // 1. Xóa sạch danh sách ghế cũ. Thao tác này sẽ kích hoạt orphanRemoval=true
                // để xóa các bản ghi Seat cũ trong DB.
                existingRoom.getSeats().clear();

                // 2. Thêm tất cả các ghế mới vào danh sách cũ (đã được xóa sạch).
                // CascadeType.ALL sẽ lưu các ghế mới này vào DB.
                existingRoom.getSeats().addAll(newSeats);
                // ------------------------------------
            }

            CinemaRoom updatedRoom = cinemaRoomRepository.save(existingRoom);

            return ResponseEntity.ok(new ResponseObject(
                    HttpStatus.OK.value(),
                    "Cinema room updated successfully",
                    CinemaRoomMapper.toCinemaRoomResponse(updatedRoom)));
        } catch (IllegalArgumentException e) {
            return buildErrorResponse(HttpStatus.NOT_FOUND, "Cinema room not found", List.of(e.getMessage()));
        } catch (Exception e) {
            return buildErrorResponse(
                    HttpStatus.INTERNAL_SERVER_ERROR, "Failed to update cinema room", List.of(e.getMessage()));
        }
    }

    private boolean hasBookedSeatsForFutureShowtimes(Long roomId) {
        try {
            List<ShowtimeDetail> futureDetails =
                    showtimeDetailRepository.findFutureShowtimeDetailsByCinemaRoomId(roomId, LocalDateTime.now());

            return futureDetails.stream()
                    .flatMap(detail -> detail.getShowTimeDetailSeats().stream())
                    .anyMatch(seat -> seat.getSeatStatus() == SeatStatus.BOOKED);
        } catch (Exception e) {
            // Fix: Preserve stack trace
            throw new BadRequestException("Error checking booked seats: " + e.getMessage(), e);
        }
    }

    @Override
    public ResponseEntity<ResponseObject> getCinemaRoomDetailById(Long id) {
        if (id == null) {
            return ResponseEntity.badRequest()
                    .body(new ResponseObject(HttpStatus.BAD_REQUEST.value(), "Cinema room ID is required", null));
        }

        Optional<CinemaRoom> optionalCinemaRoom = cinemaRoomRepository.findById(id);
        if (optionalCinemaRoom.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ResponseObject(
                            HttpStatus.NOT_FOUND.value(), "Cinema room not found with ID: " + id, null));
        }

        CinemaRoom cinemaRoom = optionalCinemaRoom.get();

        // Get all future showtime details for this room
        List<ShowtimeDetail> futureDetails =
                showtimeDetailRepository.findFutureShowtimeDetailsByCinemaRoomId(id, LocalDateTime.now());

        // Create a map of seat IDs to their status (default to AVAILABLE)
        Map<Long, SeatStatus> seatStatusMap = new HashMap<>();

        // Initialize all seats as available
        cinemaRoom.getSeats().forEach(seat -> seatStatusMap.put(seat.getId(), SeatStatus.AVAILABLE));

        // Update status for booked seats
        futureDetails.forEach(detail -> detail.getShowTimeDetailSeats().forEach(detailSeat -> {
            if (detailSeat.getSeatStatus() == SeatStatus.BOOKED) {
                seatStatusMap.put(detailSeat.getSeat().getId(), SeatStatus.BOOKED);
            }
        }));

        // Convert to response DTOs
        List<SeatResponse> seatResponses = cinemaRoom.getSeats().stream()
                .map(seat -> SeatResponse.builder()
                        .id(seat.getSeatNumber())
                        .status(seatStatusMap.get(seat.getId()))
                        .type(seat.getType())
                        .build())
                .toList();

        return ResponseEntity.ok(
                new ResponseObject(HttpStatus.OK.value(), "Retrieved seat details successfully", seatResponses));
    }

    @Override
    public ResponseEntity<ResponseObject> deleteCinemaRoom(Long id) {
        if (id == null) {
            return buildErrorResponse(
                    HttpStatus.BAD_REQUEST, "Invalid request", List.of("Cinema room ID cannot be null"));
        }

        try {
            cinemaRoomRepository
                    .findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Cinema room not found with ID: " + id));

            // Kiểm tra nếu có suất chiếu trong tương lai
            if (hasBookedSeatsForFutureShowtimes(id)) {
                return buildErrorResponse(
                        HttpStatus.CONFLICT,
                        "Cannot delete cinema room",
                        List.of("There are booked seats for future showtimes"));
            }

            softDelete(id);

            return ResponseEntity.ok(
                    new ResponseObject(HttpStatus.OK.value(), "Cinema room deleted successfully", null));
        } catch (Exception e) {
            return buildErrorResponse(
                    HttpStatus.INTERNAL_SERVER_ERROR, "Failed to delete cinema room", List.of(e.getMessage()));
        }
    }

    @Transactional
    public void softDelete(Long id) {
        CinemaRoom room = cinemaRoomRepository
                .findByCinemaRoomIdAndDeletedFalse(id)
                .orElseThrow(() -> new EntityNotFoundException("CinemaRoom not found"));

        room.setDeleted(true);
        cinemaRoomRepository.save(room);
    }
}