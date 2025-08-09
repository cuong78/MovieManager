 package com.group5.movietheater.serviceimpl;

 import com.group5.movietheater.dto.request.CinemaRoomRequest;
 import com.group5.movietheater.dto.response.CinemaRoomResponse;
 import com.group5.movietheater.dto.response.ResponseObject;
 import com.group5.movietheater.dto.response.SeatResponse;
 import com.group5.movietheater.entity.CinemaRoom;
 import com.group5.movietheater.entity.Seat;
 import com.group5.movietheater.entity.ShowtimeDetail;
 import com.group5.movietheater.entity.ShowTimeDetailSeat;
 import com.group5.movietheater.enums.ScreenType;
 import com.group5.movietheater.enums.SeatStatus;
 import com.group5.movietheater.enums.SeatType;
 import com.group5.movietheater.exception.exceptions.BadRequestException;
 import com.group5.movietheater.repository.CinemaRoomRepository;
 import com.group5.movietheater.repository.ShowtimeDetailRepository;
 import jakarta.persistence.EntityNotFoundException;
 import org.junit.jupiter.api.BeforeEach;
 import org.junit.jupiter.api.Test;
 import org.mockito.InjectMocks;
 import org.mockito.Mock;
 import org.mockito.MockitoAnnotations;
 import org.springframework.http.HttpStatus;
 import org.springframework.http.ResponseEntity;

 import java.time.LocalDateTime;
 import java.util.ArrayList;
 import java.util.Collections;
 import java.util.List;
 import java.util.Optional;

 import static org.junit.jupiter.api.Assertions.*;
 import static org.mockito.ArgumentMatchers.*;
 import static org.mockito.Mockito.*;

 public class CinemaRoomServiceImplTest{

    @Mock
    private CinemaRoomRepository cinemaRoomRepository;

    @Mock
    private ShowtimeDetailRepository showtimeDetailRepository;

    @InjectMocks
    private CinemaRoomServiceImpl cinemaRoomService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testGetAllCinemaRooms() {
        // Arrange
        List<CinemaRoom> cinemaRooms = new ArrayList<>();
        cinemaRooms.add(createCinemaRoom(1L, "Room 1", ScreenType.STANDARD, "10", "10", false));
        cinemaRooms.add(createCinemaRoom(2L, "Room 2", ScreenType.IMAX, "12", "12", false));

        when(cinemaRoomRepository.findAll()).thenReturn(cinemaRooms);

        // Act
        ResponseEntity<ResponseObject> response = cinemaRoomService.getAllCinemaRooms();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatusCode());
        assertEquals("Successfully retrieved all cinema rooms", response.getBody().getMessage());
        assertNotNull(response.getBody().getData());

        List<?> responseData = (List<?>) response.getBody().getData();
        assertEquals(2, responseData.size());
    }

    @Test
    public void testCreateCinemaRoom_ValidData() {
        // Arrange
        CinemaRoomRequest request = new CinemaRoomRequest();
        request.setRoomName("New Room");
        request.setScreenType("STANDARD");
        request.setSeatHang("10");
        request.setSeatCot("10");

        when(cinemaRoomRepository.findByRoomName("New Room")).thenReturn(Optional.empty());
        when(cinemaRoomRepository.save(any(CinemaRoom.class))).thenAnswer(invocation -> {
            CinemaRoom savedRoom = invocation.getArgument(0);
            savedRoom.setCinemaRoomId(1L);
            return savedRoom;
        });

        // Act
        ResponseEntity<ResponseObject> response = cinemaRoomService.createCinemaRoom(request);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatusCode());
        assertEquals("Cinema room created successfully", response.getBody().getMessage());
        assertNotNull(response.getBody().getData());

        verify(cinemaRoomRepository).findByRoomName("New Room");
        verify(cinemaRoomRepository).save(any(CinemaRoom.class));
    }

    @Test
    public void testCreateCinemaRoom_InvalidData() {
        // Arrange
        CinemaRoomRequest request = new CinemaRoomRequest();
        request.setRoomName("");  // Invalid: empty name
        request.setScreenType("INVALID_TYPE");  // Invalid: wrong screen type
        request.setSeatHang("-1");  // Invalid: negative number
        request.setSeatCot("0");  // Invalid: zero

        // Act
        ResponseEntity<ResponseObject> response = cinemaRoomService.createCinemaRoom(request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatusCode());
        assertTrue(response.getBody().getMessage().contains("Invalid cinema room data"));
        assertNull(response.getBody().getData());

        verify(cinemaRoomRepository, never()).save(any(CinemaRoom.class));
    }

    @Test
    public void testCreateCinemaRoom_DuplicateRoomName() {
        // Arrange
        CinemaRoomRequest request = new CinemaRoomRequest();
        request.setRoomName("Existing Room");
        request.setScreenType("STANDARD");
        request.setSeatHang("10");
        request.setSeatCot("10");

        CinemaRoom existingRoom = createCinemaRoom(1L, "Existing Room", ScreenType.STANDARD, "10", "10", false);
        when(cinemaRoomRepository.findByRoomName("Existing Room")).thenReturn(Optional.of(existingRoom));

        // Act
        ResponseEntity<ResponseObject> response = cinemaRoomService.createCinemaRoom(request);

        // Assert
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(HttpStatus.CONFLICT.value(), response.getBody().getStatusCode());
        assertTrue(response.getBody().getMessage().contains("Failed to create cinema room"));
        assertTrue(response.getBody().getMessage().contains("already exists"));
        assertNull(response.getBody().getData());

        verify(cinemaRoomRepository).findByRoomName("Existing Room");
        verify(cinemaRoomRepository, never()).save(any(CinemaRoom.class));
    }

    @Test
    public void testGetCinemaRoomById_Exists() {
        // Arrange
        Long roomId = 1L;
        CinemaRoom cinemaRoom = createCinemaRoom(roomId, "Test Room", ScreenType.STANDARD, "10", "10", false);
        when(cinemaRoomRepository.findById(roomId)).thenReturn(Optional.of(cinemaRoom));

        // Act
        ResponseEntity<ResponseObject> response = cinemaRoomService.getCinemaRoomById(roomId);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatusCode());
        assertEquals("Successfully retrieved cinema room", response.getBody().getMessage());
        assertNotNull(response.getBody().getData());

        verify(cinemaRoomRepository).findById(roomId);
    }

    @Test
    public void testGetCinemaRoomById_NotExists() {
        // Arrange
        Long roomId = 999L;
        when(cinemaRoomRepository.findById(roomId)).thenReturn(Optional.empty());

        // Act
        ResponseEntity<ResponseObject> response = cinemaRoomService.getCinemaRoomById(roomId);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND.value(), response.getBody().getStatusCode());
        assertTrue(response.getBody().getMessage().contains("Cinema room not found"));
        assertNull(response.getBody().getData());

        verify(cinemaRoomRepository).findById(roomId);
    }

    @Test
    public void testGetCinemaRoomPageCount() {
        // Arrange
        int size = 10;
        when(cinemaRoomRepository.count()).thenReturn(25L);

        // Act
        ResponseEntity<ResponseObject> response = cinemaRoomService.getCinemaRoomPageCount(size);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatusCode());
        assertEquals("Total pages for cinema rooms", response.getBody().getMessage());
        assertEquals(3, response.getBody().getData());

        verify(cinemaRoomRepository).count();
    }

    @Test
    public void testUpdateCinemaRoom_ValidData() {
        // Arrange
        Long roomId = 1L;
        CinemaRoomRequest request = new CinemaRoomRequest();
        request.setRoomName("Updated Room");
        request.setScreenType("IMAX");
        request.setSeatHang("12");
        request.setSeatCot("12");

        CinemaRoom existingRoom = createCinemaRoom(roomId, "Test Room", ScreenType.STANDARD, "10", "10", false);
        when(cinemaRoomRepository.findById(roomId)).thenReturn(Optional.of(existingRoom));
        when(cinemaRoomRepository.findByRoomName("Updated Room")).thenReturn(Optional.empty());
        when(showtimeDetailRepository.findFutureShowtimeDetailsByCinemaRoomId(eq(roomId), any(LocalDateTime.class)))
                .thenReturn(Collections.emptyList());
        when(cinemaRoomRepository.save(any(CinemaRoom.class))).thenReturn(existingRoom);

        // Act
        ResponseEntity<ResponseObject> response = cinemaRoomService.updateCinemaRoom(roomId, request);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatusCode());
        assertEquals("Cinema room updated successfully", response.getBody().getMessage());
        assertNotNull(response.getBody().getData());

        verify(cinemaRoomRepository).findById(roomId);
        verify(cinemaRoomRepository).findByRoomName("Updated Room");
        verify(showtimeDetailRepository).findFutureShowtimeDetailsByCinemaRoomId(eq(roomId),
 any(LocalDateTime.class));
        verify(cinemaRoomRepository).save(any(CinemaRoom.class));
    }

    @Test
    public void testUpdateCinemaRoom_InvalidData() {
        // Arrange
        Long roomId = 1L;
        CinemaRoomRequest request = new CinemaRoomRequest();
        request.setRoomName("");  // Invalid: empty name
        request.setScreenType("INVALID_TYPE");  // Invalid: wrong screen type
        request.setSeatHang("-1");  // Invalid: negative number
        request.setSeatCot("0");  // Invalid: zero

        // Act
        ResponseEntity<ResponseObject> response = cinemaRoomService.updateCinemaRoom(roomId, request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatusCode());
        assertTrue(response.getBody().getMessage().contains("Invalid cinema room data"));
        assertNull(response.getBody().getData());

        verify(cinemaRoomRepository, never()).save(any(CinemaRoom.class));
    }

    @Test
    public void testUpdateCinemaRoom_NotExists() {
        // Arrange
        Long roomId = 999L;
        CinemaRoomRequest request = new CinemaRoomRequest();
        request.setRoomName("Updated Room");
        request.setScreenType("STANDARD");
        request.setSeatHang("10");
        request.setSeatCot("10");

        when(cinemaRoomRepository.findById(roomId)).thenReturn(Optional.empty());

        // Act
        ResponseEntity<ResponseObject> response = cinemaRoomService.updateCinemaRoom(roomId, request);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND.value(), response.getBody().getStatusCode());
        assertTrue(response.getBody().getMessage().contains("Cinema room not found"));
        assertNull(response.getBody().getData());

        verify(cinemaRoomRepository).findById(roomId);
        verify(cinemaRoomRepository, never()).save(any(CinemaRoom.class));
    }

    @Test
    public void testUpdateCinemaRoom_DuplicateRoomName() {
        // Arrange
        Long roomId = 1L;
        CinemaRoomRequest request = new CinemaRoomRequest();
        request.setRoomName("Existing Room");
        request.setScreenType("STANDARD");
        request.setSeatHang("10");
        request.setSeatCot("10");

        CinemaRoom currentRoom = createCinemaRoom(roomId, "Current Room", ScreenType.STANDARD, "10", "10", false);
        CinemaRoom existingRoom = createCinemaRoom(2L, "Existing Room", ScreenType.STANDARD, "10", "10", false);

        when(cinemaRoomRepository.findById(roomId)).thenReturn(Optional.of(currentRoom));
        when(cinemaRoomRepository.findByRoomName("Existing Room")).thenReturn(Optional.of(existingRoom));

        // Act
        ResponseEntity<ResponseObject> response = cinemaRoomService.updateCinemaRoom(roomId, request);

        // Assert
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(HttpStatus.CONFLICT.value(), response.getBody().getStatusCode());
        assertTrue(response.getBody().getMessage().contains("Invalid cinema room data"));
        assertTrue(response.getBody().getMessage().contains("already exists for another room"));
        assertNull(response.getBody().getData());

        verify(cinemaRoomRepository).findById(roomId);
        verify(cinemaRoomRepository).findByRoomName("Existing Room");
        verify(cinemaRoomRepository, never()).save(any(CinemaRoom.class));
    }

    @Test
    public void testGetCinemaRoomDetailById_Exists() {
        // Arrange
        Long roomId = 1L;
        CinemaRoom cinemaRoom = createCinemaRoom(roomId, "Test Room", ScreenType.STANDARD, "2", "2", false);
        List<Seat> seats = new ArrayList<>();
        seats.add(createSeat(1L, cinemaRoom, "A1", SeatType.NORMAL));
        seats.add(createSeat(2L, cinemaRoom, "A2", SeatType.NORMAL));
        seats.add(createSeat(3L, cinemaRoom, "B1", SeatType.VIP));
        seats.add(createSeat(4L, cinemaRoom, "B2", SeatType.VIP));
        cinemaRoom.setSeats(seats);

        when(cinemaRoomRepository.findById(roomId)).thenReturn(Optional.of(cinemaRoom));
        when(showtimeDetailRepository.findFutureShowtimeDetailsByCinemaRoomId(eq(roomId), any(LocalDateTime.class)))
                .thenReturn(Collections.emptyList());

        // Act
        ResponseEntity<ResponseObject> response = cinemaRoomService.getCinemaRoomDetailById(roomId);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatusCode());
        assertEquals("Retrieved seat details successfully", response.getBody().getMessage());
        assertNotNull(response.getBody().getData());

        List<?> responseData = (List<?>) response.getBody().getData();
        assertEquals(4, responseData.size());

        verify(cinemaRoomRepository).findById(roomId);
        verify(showtimeDetailRepository).findFutureShowtimeDetailsByCinemaRoomId(eq(roomId),
 any(LocalDateTime.class));
    }

    @Test
    public void testGetCinemaRoomDetailById_NotExists() {
        // Arrange
        Long roomId = 999L;
        when(cinemaRoomRepository.findById(roomId)).thenReturn(Optional.empty());

        // Act
        ResponseEntity<ResponseObject> response = cinemaRoomService.getCinemaRoomDetailById(roomId);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND.value(), response.getBody().getStatusCode());
        assertTrue(response.getBody().getMessage().contains("Cinema room not found"));
        assertNull(response.getBody().getData());

        verify(cinemaRoomRepository).findById(roomId);
    }

    @Test
    public void testDeleteCinemaRoom_Exists() {
        // Arrange
        Long roomId = 1L;
        CinemaRoom cinemaRoom = createCinemaRoom(roomId, "Test Room", ScreenType.STANDARD, "10", "10", false);
        when(cinemaRoomRepository.findById(roomId)).thenReturn(Optional.of(cinemaRoom));
        when(showtimeDetailRepository.findFutureShowtimeDetailsByCinemaRoomId(eq(roomId), any(LocalDateTime.class)))
                .thenReturn(Collections.emptyList());
        when(cinemaRoomRepository.findByCinemaRoomIdAndDeletedFalse(roomId)).thenReturn(Optional.of(cinemaRoom));

        // Act
        ResponseEntity<ResponseObject> response = cinemaRoomService.deleteCinemaRoom(roomId);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatusCode());
        assertEquals("Cinema room deleted successfully", response.getBody().getMessage());
        assertNull(response.getBody().getData());

        verify(cinemaRoomRepository).findById(roomId);
        verify(showtimeDetailRepository).findFutureShowtimeDetailsByCinemaRoomId(eq(roomId),
 any(LocalDateTime.class));
        verify(cinemaRoomRepository).findByCinemaRoomIdAndDeletedFalse(roomId);
        verify(cinemaRoomRepository).save(cinemaRoom);
        assertTrue(cinemaRoom.isDeleted());
    }

    @Test
    public void testDeleteCinemaRoom_NotExists() {
        // Arrange
        Long roomId = 999L;
        when(cinemaRoomRepository.findById(roomId)).thenReturn(Optional.empty());

        // Act
        ResponseEntity<ResponseObject> response = cinemaRoomService.deleteCinemaRoom(roomId);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.getBody().getStatusCode());
        assertTrue(response.getBody().getMessage().contains("Failed to delete cinema room"));
        assertNull(response.getBody().getData());

        verify(cinemaRoomRepository).findById(roomId);
    }

    @Test
    public void testDeleteCinemaRoom_WithBookedSeats() {
        // Arrange
        Long roomId = 1L;
        CinemaRoom cinemaRoom = createCinemaRoom(roomId, "Test Room", ScreenType.STANDARD, "10", "10", false);
        when(cinemaRoomRepository.findById(roomId)).thenReturn(Optional.of(cinemaRoom));

        // Mock that there are booked seats for future showtimes
        ShowtimeDetail mockDetail = mock(ShowtimeDetail.class);
        List<ShowtimeDetail> futureDetails = new ArrayList<>();
        futureDetails.add(mockDetail);

        // Set up the mock to return booked seats
        when(showtimeDetailRepository.findFutureShowtimeDetailsByCinemaRoomId(eq(roomId), any(LocalDateTime.class)))
                .thenReturn(futureDetails);

        // Create a mock ShowTimeDetailSeat with BOOKED status
        ShowTimeDetailSeat bookedSeat = mock(ShowTimeDetailSeat.class);
        Seat seat = mock(Seat.class);
        when(bookedSeat.getSeatStatus()).thenReturn(SeatStatus.BOOKED);
        when(bookedSeat.getSeat()).thenReturn(seat);

        // Mock the behavior to simulate booked seats
        when(mockDetail.getShowTimeDetailSeats()).thenReturn(Collections.singletonList(bookedSeat));

        // Act
        ResponseEntity<ResponseObject> response = cinemaRoomService.deleteCinemaRoom(roomId);

        // Assert
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(HttpStatus.CONFLICT.value(), response.getBody().getStatusCode());
        assertTrue(response.getBody().getMessage().contains("Cannot delete cinema room"));
        assertTrue(response.getBody().getMessage().contains("There are booked seats for future showtimes"));
        assertNull(response.getBody().getData());

        verify(cinemaRoomRepository).findById(roomId);
        verify(cinemaRoomRepository, never()).save(any(CinemaRoom.class));
    }

    // Helper methods
    private CinemaRoom createCinemaRoom(Long id, String name, ScreenType screenType, String seatHang, String seatCot,
 boolean deleted) {
        CinemaRoom room = new CinemaRoom();
        room.setCinemaRoomId(id);
        room.setRoomName(name);
        room.setScreenType(screenType);
        room.setSeatHang(seatHang);
        room.setSeatCot(seatCot);
        room.setDeleted(deleted);

        // Create a non-null seats list with some sample seats
        List<Seat> seats = new ArrayList<>();
        int rows = Integer.parseInt(seatHang);
        int cols = Integer.parseInt(seatCot);
        for (int row = 1; row <= Math.min(rows, 2); row++) {
            for (int col = 1; col <= Math.min(cols, 2); col++) {
                String rowChar = String.valueOf((char) ('A' + row - 1));
                String seatNumber = rowChar + col;
                SeatType seatType = (row > rows - 2) ? SeatType.VIP : SeatType.NORMAL;

                Seat seat = new Seat();
                seat.setId((long) ((row-1) * cols + col));
                seat.setCinemaRoom(room);
                seat.setSeatNumber(seatNumber);
                seat.setType(seatType);
                seats.add(seat);
            }
        }
        room.setSeats(seats);

        return room;
    }

    private Seat createSeat(Long id, CinemaRoom room, String seatNumber, SeatType type) {
        Seat seat = new Seat();
        seat.setId(id);
        seat.setCinemaRoom(room);
        seat.setSeatNumber(seatNumber);
        seat.setType(type);
        return seat;
    }

    private ShowTimeDetailSeat createMockShowtimeDetailSeatWithStatus(SeatStatus status) {
        ShowTimeDetailSeat detailSeat = mock(ShowTimeDetailSeat.class);
        Seat seat = mock(Seat.class);
        when(detailSeat.getSeatStatus()).thenReturn(status);
        when(detailSeat.getSeat()).thenReturn(seat);
        return detailSeat;
    }
    @Test
    public void testValidateCinemaRoomRequest_NullRequest() {
        // Act through public method
        CinemaRoomRequest nullRequest = null;
        ResponseEntity<ResponseObject> response = cinemaRoomService.createCinemaRoom(nullRequest);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().getMessage().contains("Request body cannot be null"));
    }

    @Test
    public void testValidateCinemaRoomRequest_RoomNameTooLong() {
        // Arrange
        CinemaRoomRequest request = new CinemaRoomRequest();
        request.setRoomName("A".repeat(51)); // 51 characters
        request.setScreenType("STANDARD");
        request.setSeatHang("10");
        request.setSeatCot("10");

        // Act through public method
        ResponseEntity<ResponseObject> response = cinemaRoomService.createCinemaRoom(request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().getMessage().contains("Room name cannot exceed 50 characters"));
    }

    @Test
    public void testValidateCinemaRoomRequest_MissingScreenType() {
        // Arrange
        CinemaRoomRequest request = new CinemaRoomRequest();
        request.setRoomName("Test Room");
        request.setScreenType("");
        request.setSeatHang("10");
        request.setSeatCot("10");

        // Act through public method
        ResponseEntity<ResponseObject> response = cinemaRoomService.createCinemaRoom(request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().getMessage().contains("Screen type is required"));
    }

    @Test
    public void testValidateSeatDimension_MissingValue() {
        // Arrange
        CinemaRoomRequest request = new CinemaRoomRequest();
        request.setRoomName("Test Room");
        request.setScreenType("STANDARD");
        request.setSeatHang(null); // Missing value
        request.setSeatCot(""); // Missing value

        // Act through public method
        ResponseEntity<ResponseObject> response = cinemaRoomService.createCinemaRoom(request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().getMessage().contains("seatHang is required"));
        assertTrue(response.getBody().getMessage().contains("seatCot is required"));
    }

    @Test
    public void testValidateSeatDimension_TooManyRows() {
        // Arrange
        CinemaRoomRequest request = new CinemaRoomRequest();
        request.setRoomName("Test Room");
        request.setScreenType("STANDARD");
        request.setSeatHang("27"); // Too many rows
        request.setSeatCot("10");

        // Act through public method
        ResponseEntity<ResponseObject> response = cinemaRoomService.createCinemaRoom(request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().getMessage().contains("Maximum 26 rows (A-Z) allowed for seatHang"));
    }

    @Test
    public void testValidateSeatDimension_TooManyColumns() {
        // Arrange
        CinemaRoomRequest request = new CinemaRoomRequest();
        request.setRoomName("Test Room");
        request.setScreenType("STANDARD");
        request.setSeatHang("10");
        request.setSeatCot("51"); // Too many columns

        // Act through public method
        ResponseEntity<ResponseObject> response = cinemaRoomService.createCinemaRoom(request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().getMessage().contains("Maximum 50 columns allowed for seatCot"));
    }

    @Test
    public void testValidateSeatDimension_InvalidNumber() {
        // Arrange
        CinemaRoomRequest request = new CinemaRoomRequest();
        request.setRoomName("Test Room");
        request.setScreenType("STANDARD");
        request.setSeatHang("abc"); // Invalid number
        request.setSeatCot("10");

        // Act through public method
        ResponseEntity<ResponseObject> response = cinemaRoomService.createCinemaRoom(request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().getMessage().contains("seatHang must be a valid integer number"));
    }

    // The rest of your test methods remain unchanged as they already test through public methods
    @Test
    public void testGetAllCinemaRooms_Exception() {
        // Arrange
        when(cinemaRoomRepository.findAll()).thenThrow(new RuntimeException("Database error"));

        // Act
        ResponseEntity<ResponseObject> response = cinemaRoomService.getAllCinemaRooms();

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Failed to retrieve cinema rooms: Database error", response.getBody().getMessage());
        assertTrue(response.getBody().getMessage().contains("Database error"));
    }

    @Test
    public void testGetCinemaRoomById_NullId() {
        // Act
        ResponseEntity<ResponseObject> response = cinemaRoomService.getCinemaRoomById(null);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Invalid request: Cinema room ID cannot be null", response.getBody().getMessage());
        assertTrue(response.getBody().getMessage().contains("Cinema room ID cannot be null"));
    }

    @Test
    public void testGetCinemaRoomById_Exception() {
        // Arrange
        Long roomId = 1L;
        when(cinemaRoomRepository.findById(roomId)).thenThrow(new RuntimeException("Database error"));

        // Act
        ResponseEntity<ResponseObject> response = cinemaRoomService.getCinemaRoomById(roomId);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Failed to retrieve cinema room: Database error", response.getBody().getMessage());
        assertTrue(response.getBody().getMessage().contains("Database error"));
    }

    @Test
    public void testGetCinemaRoomPageCount_InvalidSize() {
        // Act
        ResponseEntity<ResponseObject> response = cinemaRoomService.getCinemaRoomPageCount(0);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Size must be greater than 0", response.getBody().getMessage());
    }

    @Test
    public void testUpdateCinemaRoom_NullId() {
        // Arrange
        CinemaRoomRequest request = new CinemaRoomRequest();
        request.setRoomName("Updated Room");
        request.setScreenType("STANDARD");
        request.setSeatHang("10");
        request.setSeatCot("10");

        // Act
        ResponseEntity<ResponseObject> response = cinemaRoomService.updateCinemaRoom(null, request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Invalid request: Cinema room ID cannot be null", response.getBody().getMessage());
        assertTrue(response.getBody().getMessage().contains("Cinema room ID cannot be null"));
    }

    @Test
    public void testUpdateCinemaRoom_Exception() {
        // Arrange
        Long roomId = 1L;
        CinemaRoomRequest request = new CinemaRoomRequest();
        request.setRoomName("Updated Room");
        request.setScreenType("STANDARD");
        request.setSeatHang("10");
        request.setSeatCot("10");

        when(cinemaRoomRepository.findById(roomId)).thenThrow(new RuntimeException("Database error"));

        // Act
        ResponseEntity<ResponseObject> response = cinemaRoomService.updateCinemaRoom(roomId, request);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Failed to update cinema room: Database error", response.getBody().getMessage());
        assertTrue(response.getBody().getMessage().contains("Database error"));
    }

    @Test
    public void testHasBookedSeatsForFutureShowtimes_Exception() {
        // Arrange
        Long roomId = 1L;
        CinemaRoom cinemaRoom = createCinemaRoom(roomId, "Test Room", ScreenType.STANDARD, "10", "10", false);

        when(cinemaRoomRepository.findById(roomId)).thenReturn(Optional.of(cinemaRoom));
        when(showtimeDetailRepository.findFutureShowtimeDetailsByCinemaRoomId(eq(roomId), any(LocalDateTime.class)))
                .thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        ResponseEntity<ResponseObject> response = cinemaRoomService.deleteCinemaRoom(roomId);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(response.getBody().getMessage().contains("Failed to delete cinema room"));
        assertTrue(response.getBody().getMessage().contains("Database error"));
    }

    @Test
    public void testGetCinemaRoomDetailById_NullId() {
        // Act
        ResponseEntity<ResponseObject> response = cinemaRoomService.getCinemaRoomDetailById(null);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Cinema room ID is required", response.getBody().getMessage());
    }

    @Test
    public void testGetCinemaRoomDetailById_BookedSeats() {
        // Arrange
        Long roomId = 1L;
        CinemaRoom cinemaRoom = createCinemaRoom(roomId, "Test Room", ScreenType.STANDARD, "2", "2", false);

        // Create a booked seat
        Seat bookedSeat = createSeat(1L, cinemaRoom, "A1", SeatType.NORMAL);
        cinemaRoom.setSeats(List.of(bookedSeat));

        ShowtimeDetail showtimeDetail = mock(ShowtimeDetail.class);
        ShowTimeDetailSeat detailSeat = createMockShowtimeDetailSeatWithStatus(SeatStatus.BOOKED);
        when(detailSeat.getSeat()).thenReturn(bookedSeat);
        when(showtimeDetail.getShowTimeDetailSeats()).thenReturn(List.of(detailSeat));

        when(cinemaRoomRepository.findById(roomId)).thenReturn(Optional.of(cinemaRoom));
        when(showtimeDetailRepository.findFutureShowtimeDetailsByCinemaRoomId(eq(roomId), any(LocalDateTime.class)))
                .thenReturn(List.of(showtimeDetail));

        // Act
        ResponseEntity<ResponseObject> response = cinemaRoomService.getCinemaRoomDetailById(roomId);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        List<SeatResponse> seats = (List<SeatResponse>) response.getBody().getData();
        assertEquals(SeatStatus.BOOKED, seats.get(0).getStatus());
    }

    @Test
    public void testDeleteCinemaRoom_NullId() {
        // Act
        ResponseEntity<ResponseObject> response = cinemaRoomService.deleteCinemaRoom(null);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Invalid request: Cinema room ID cannot be null", response.getBody().getMessage());
        assertTrue(response.getBody().getMessage().contains("Cinema room ID cannot be null"));
    }

    @Test
    public void testCreateCinemaRoom_ExceptionDuringSave() {
        // Arrange
        CinemaRoomRequest request = new CinemaRoomRequest();
        request.setRoomName("New Room");
        request.setScreenType("STANDARD");
        request.setSeatHang("10");
        request.setSeatCot("10");

        when(cinemaRoomRepository.findByRoomName("New Room")).thenReturn(Optional.empty());
        when(cinemaRoomRepository.save(any(CinemaRoom.class))).thenThrow(new RuntimeException("Database error"));

        // Act
        ResponseEntity<ResponseObject> response = cinemaRoomService.createCinemaRoom(request);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Failed to create cinema room: Database error", response.getBody().getMessage());
    }

    @Test
    public void testUpdateCinemaRoom_SeatDimensionsChanged() {
        // Arrange
        Long roomId = 1L;
        CinemaRoomRequest request = new CinemaRoomRequest();
        request.setRoomName("Updated Room");
        request.setScreenType("STANDARD");
        request.setSeatHang("12"); // Changed from 10
        request.setSeatCot("12"); // Changed from 10

        CinemaRoom existingRoom = createCinemaRoom(roomId, "Test Room", ScreenType.STANDARD, "10", "10", false);
        when(cinemaRoomRepository.findById(roomId)).thenReturn(Optional.of(existingRoom));
        when(cinemaRoomRepository.findByRoomName("Updated Room")).thenReturn(Optional.empty());
        when(showtimeDetailRepository.findFutureShowtimeDetailsByCinemaRoomId(eq(roomId), any(LocalDateTime.class)))
                .thenReturn(Collections.emptyList());
        when(cinemaRoomRepository.save(any(CinemaRoom.class))).thenReturn(existingRoom);

        // Act
        ResponseEntity<ResponseObject> response = cinemaRoomService.updateCinemaRoom(roomId, request);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Cinema room updated successfully", response.getBody().getMessage());
        assertNotNull(response.getBody().getData());
        assertEquals(144, existingRoom.getSeats().size()); // Verify seats were regenerated
    }

    @Test
    public void testUpdateCinemaRoom_SeatDimensionsNotChanged() {
        // Arrange
        Long roomId = 1L;
        CinemaRoomRequest request = new CinemaRoomRequest();
        request.setRoomName("Updated Room");
        request.setScreenType("STANDARD");
        request.setSeatHang("10"); // Same as existing
        request.setSeatCot("10"); // Same as existing

        CinemaRoom existingRoom = createCinemaRoom(roomId, "Test Room", ScreenType.STANDARD, "10", "10", false);
        int originalSeatCount = existingRoom.getSeats().size();
        when(cinemaRoomRepository.findById(roomId)).thenReturn(Optional.of(existingRoom));
        when(cinemaRoomRepository.findByRoomName("Updated Room")).thenReturn(Optional.empty());
        when(showtimeDetailRepository.findFutureShowtimeDetailsByCinemaRoomId(eq(roomId), any(LocalDateTime.class)))
                .thenReturn(Collections.emptyList());
        when(cinemaRoomRepository.save(any(CinemaRoom.class))).thenReturn(existingRoom);

        // Act
        ResponseEntity<ResponseObject> response = cinemaRoomService.updateCinemaRoom(roomId, request);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Cinema room updated successfully", response.getBody().getMessage());
        assertNotNull(response.getBody().getData());
        assertEquals(originalSeatCount, existingRoom.getSeats().size()); // Verify seats weren't regenerated
    }

    @Test
    public void testSoftDelete_Success() {
        // Arrange
        Long roomId = 1L;
        CinemaRoom cinemaRoom = createCinemaRoom(roomId, "Test Room", ScreenType.STANDARD, "10", "10", false);
        when(cinemaRoomRepository.findByCinemaRoomIdAndDeletedFalse(roomId)).thenReturn(Optional.of(cinemaRoom));
        when(cinemaRoomRepository.save(cinemaRoom)).thenReturn(cinemaRoom);

        // Act
        cinemaRoomService.softDelete(roomId);

        // Assert
        assertTrue(cinemaRoom.isDeleted());
        verify(cinemaRoomRepository).save(cinemaRoom);
    }

    @Test
    public void testSoftDelete_NotFound() {
        // Arrange
        Long roomId = 999L;
        when(cinemaRoomRepository.findByCinemaRoomIdAndDeletedFalse(roomId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(EntityNotFoundException.class, () -> {
            cinemaRoomService.softDelete(roomId);
        });
    }

    @Test
    public void testValidateCinemaRoomRequest_InvalidScreenType() {
        // Arrange
        CinemaRoomRequest request = new CinemaRoomRequest();
        request.setRoomName("Test Room");
        request.setScreenType("INVALID_TYPE");
        request.setSeatHang("10");
        request.setSeatCot("10");

        // Act through public method
        ResponseEntity<ResponseObject> response = cinemaRoomService.createCinemaRoom(request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().getMessage().contains("Invalid screen type"));
    }

    @Test
    public void testValidateCinemaRoomRequest_SeatDimensionsTooSmall() {
        // Arrange
        CinemaRoomRequest request = new CinemaRoomRequest();
        request.setRoomName("Test Room");
        request.setScreenType("STANDARD");
        request.setSeatHang("0"); // Too small
        request.setSeatCot("0"); // Too small

        // Act through public method
        ResponseEntity<ResponseObject> response = cinemaRoomService.createCinemaRoom(request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().getMessage().contains("must be at least 1"));
    }

    @Test
    public void testGetCinemaRoomDetailById_NoFutureShowtimes() {
        // Arrange
        Long roomId = 1L;
        CinemaRoom cinemaRoom = createCinemaRoom(roomId, "Test Room", ScreenType.STANDARD, "2", "2", false);
        when(cinemaRoomRepository.findById(roomId)).thenReturn(Optional.of(cinemaRoom));
        when(showtimeDetailRepository.findFutureShowtimeDetailsByCinemaRoomId(eq(roomId), any(LocalDateTime.class)))
                .thenReturn(Collections.emptyList());

        // Act
        ResponseEntity<ResponseObject> response = cinemaRoomService.getCinemaRoomDetailById(roomId);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        List<SeatResponse> seats = (List<SeatResponse>) response.getBody().getData();
        assertEquals(4, seats.size());
        assertTrue(seats.stream().allMatch(s -> s.getStatus() == SeatStatus.AVAILABLE));
    }

    @Test
    public void testHasBookedSeatsForFutureShowtimes_NoBookedSeats() {
        // Arrange
        Long roomId = 1L;
        CinemaRoom cinemaRoom = createCinemaRoom(roomId, "Test Room", ScreenType.STANDARD, "10", "10", false);

        when(cinemaRoomRepository.findById(roomId)).thenReturn(Optional.of(cinemaRoom));
        when(showtimeDetailRepository.findFutureShowtimeDetailsByCinemaRoomId(eq(roomId), any(LocalDateTime.class)))
                .thenReturn(Collections.emptyList());
        when(cinemaRoomRepository.findByCinemaRoomIdAndDeletedFalse(roomId)).thenReturn(Optional.of(cinemaRoom));
        when(cinemaRoomRepository.save(any(CinemaRoom.class))).thenReturn(cinemaRoom);

        // Act
        ResponseEntity<ResponseObject> response = cinemaRoomService.deleteCinemaRoom(roomId);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        // Nếu có booked seats, service sẽ trả về CONFLICT (409)
        // Nếu không có booked seats, service sẽ trả về OK (200)
    }

    @Test
    public void testHasBookedSeatsForFutureShowtimes_WithBookedSeats() {
        // Arrange
        Long roomId = 1L;
        CinemaRoom cinemaRoom = createCinemaRoom(roomId, "Test Room", ScreenType.STANDARD, "10", "10", false);

        // Mock booked seats
        ShowtimeDetail showtimeDetail = mock(ShowtimeDetail.class);
        ShowTimeDetailSeat bookedSeat = mock(ShowTimeDetailSeat.class);
        when(bookedSeat.getSeatStatus()).thenReturn(SeatStatus.BOOKED);
        when(showtimeDetail.getShowTimeDetailSeats()).thenReturn(List.of(bookedSeat));

        when(cinemaRoomRepository.findById(roomId)).thenReturn(Optional.of(cinemaRoom));
        when(showtimeDetailRepository.findFutureShowtimeDetailsByCinemaRoomId(eq(roomId), any(LocalDateTime.class)))
                .thenReturn(List.of(showtimeDetail));

        // Act
        ResponseEntity<ResponseObject> response = cinemaRoomService.deleteCinemaRoom(roomId);

        // Assert
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertTrue(response.getBody().getMessage().contains("Cannot delete cinema room"));
        assertTrue(response.getBody().getMessage().contains("booked seats"));
    }
    @Test
    public void testValidateCinemaRoomRequest_ValidScreenType() {
        // Arrange
        CinemaRoomRequest request = new CinemaRoomRequest();
        request.setRoomName("Test Room");
        request.setScreenType("STANDARD"); // Valid screen type
        request.setSeatHang("10");
        request.setSeatCot("10");

        // Act through public method
        ResponseEntity<ResponseObject> response = cinemaRoomService.createCinemaRoom(request);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertFalse(response.getBody().getMessage().contains("Invalid screen type"));
    }


    @Test
    public void testValidateCinemaRoomRequest_EmptyErrorsList() {
        // Arrange
        CinemaRoomRequest validRequest = new CinemaRoomRequest();
        validRequest.setRoomName("Valid Room");
        validRequest.setScreenType("STANDARD");
        validRequest.setSeatHang("10");
        validRequest.setSeatCot("10");

        CinemaRoom savedRoom = createCinemaRoom(1L, "Valid Room", ScreenType.STANDARD, "10", "10", false);

        when(cinemaRoomRepository.findByRoomName("Valid Room")).thenReturn(Optional.empty());
        when(cinemaRoomRepository.save(any(CinemaRoom.class))).thenReturn(savedRoom);

        // Act
        ResponseEntity<ResponseObject> response = cinemaRoomService.createCinemaRoom(validRequest);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody().getData());
        assertEquals("Cinema room created successfully", response.getBody().getMessage());
    }

    @Test
    public void testUpdateCinemaRoom_RoomNameUnchanged() {
        // Arrange
        Long roomId = 1L;
        CinemaRoomRequest request = new CinemaRoomRequest();
        request.setRoomName("Existing Room"); // Same as existing
        request.setScreenType("STANDARD");
        request.setSeatHang("10");
        request.setSeatCot("10");

        CinemaRoom existingRoom = createCinemaRoom(roomId, "Existing Room", ScreenType.STANDARD, "10", "10", false);
        when(cinemaRoomRepository.findById(roomId)).thenReturn(Optional.of(existingRoom));
        when(showtimeDetailRepository.findFutureShowtimeDetailsByCinemaRoomId(eq(roomId), any(LocalDateTime.class)))
                .thenReturn(Collections.emptyList());
        when(cinemaRoomRepository.save(any(CinemaRoom.class))).thenReturn(existingRoom);

        // Act
        ResponseEntity<ResponseObject> response = cinemaRoomService.updateCinemaRoom(roomId, request);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testHasBookedSeatsForFutureShowtimes_AvailableSeats() {
        // Arrange
        Long roomId = 1L;
        CinemaRoom cinemaRoom = createCinemaRoom(roomId, "Test Room", ScreenType.STANDARD, "10", "10", false);

        // Mock available seats
        ShowtimeDetail showtimeDetail = mock(ShowtimeDetail.class);
        ShowTimeDetailSeat availableSeat = mock(ShowTimeDetailSeat.class);
        when(availableSeat.getSeatStatus()).thenReturn(SeatStatus.AVAILABLE);
        when(showtimeDetail.getShowTimeDetailSeats()).thenReturn(List.of(availableSeat));

        when(cinemaRoomRepository.findById(roomId)).thenReturn(Optional.of(cinemaRoom));
        when(showtimeDetailRepository.findFutureShowtimeDetailsByCinemaRoomId(eq(roomId), any(LocalDateTime.class)))
                .thenReturn(List.of(showtimeDetail));
        when(cinemaRoomRepository.findByCinemaRoomIdAndDeletedFalse(roomId)).thenReturn(Optional.of(cinemaRoom));
        when(cinemaRoomRepository.save(any(CinemaRoom.class))).thenAnswer(invocation -> {
            CinemaRoom saved = invocation.getArgument(0);
            saved.setDeleted(true); // Giả lập hành vi save
            return saved;
        });

        // Act
        ResponseEntity<ResponseObject> response = cinemaRoomService.deleteCinemaRoom(roomId);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(cinemaRoom.isDeleted()); // Kiểm tra phòng đã được đánh dấu deleted
    }

    @Test
    public void testGetCinemaRoomDetailById_AvailableSeats() {
        // Arrange
        Long roomId = 1L;
        CinemaRoom cinemaRoom = createCinemaRoom(roomId, "Test Room", ScreenType.STANDARD, "2", "2", false);
        when(cinemaRoomRepository.findById(roomId)).thenReturn(Optional.of(cinemaRoom));

        ShowtimeDetail showtimeDetail = mock(ShowtimeDetail.class);
        ShowTimeDetailSeat detailSeat = createMockShowtimeDetailSeatWithStatus(SeatStatus.AVAILABLE);
        when(showtimeDetail.getShowTimeDetailSeats()).thenReturn(List.of(detailSeat));

        when(showtimeDetailRepository.findFutureShowtimeDetailsByCinemaRoomId(eq(roomId), any(LocalDateTime.class)))
                .thenReturn(List.of(showtimeDetail));

        // Act
        ResponseEntity<ResponseObject> response = cinemaRoomService.getCinemaRoomDetailById(roomId);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        List<SeatResponse> seats = (List<SeatResponse>) response.getBody().getData();
        assertEquals(SeatStatus.AVAILABLE, seats.get(0).getStatus());
    }
 }
