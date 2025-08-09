package com.group5.movietheater.serviceimpl;

import com.group5.movietheater.dto.request.ShowtimeRequest;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.dto.response.ShowtimeResponse;
import com.group5.movietheater.entity.*;
import com.group5.movietheater.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ShowtimeServiceImplTest {

    @Mock
    private ShowtimeRepository showtimeRepository;

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private CinemaRoomRepository cinemaRoomRepository;

    @Mock
    private TicketRepository ticketRepository;

    @InjectMocks
    private ShowtimeServiceImpl showtimeService;

    // ============== CREATE SHOWTIME TESTS ==============

    @Test
    void testCreateShowtime_WhenMovieNotFound_ShouldReturnInternalServerError() {
        // Arrange
        ShowtimeRequest request = new ShowtimeRequest(1L, 1L);

        when(movieRepository.findById(1L)).thenReturn(Optional.empty());

        // Act
        ResponseObject response = showtimeService.createShowtime(request);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.getStatusCode());
        assertTrue(response.getMessage().contains("Movie not found with ID: 1"));

        verify(movieRepository, times(1)).findById(1L);
        verify(cinemaRoomRepository, never()).findById(any());
        verify(showtimeRepository, never()).save(any());
    }

    @Test
    void testCreateShowtime_WhenMovieIsDeleted_ShouldReturnBadRequest() {
        // Arrange
        ShowtimeRequest request = new ShowtimeRequest(1L, 1L);
        Movie deletedMovie = createMovie(1L, "Deleted Movie", true);

        when(movieRepository.findById(1L)).thenReturn(Optional.of(deletedMovie));

        // Act
        ResponseObject response = showtimeService.createShowtime(request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatusCode());
        assertEquals("Cannot create showtime for deleted movie", response.getMessage());

        verify(movieRepository, times(1)).findById(1L);
        verify(cinemaRoomRepository, never()).findById(any());
        verify(showtimeRepository, never()).save(any());
    }

    @Test
    void testCreateShowtime_WhenCinemaRoomNotFound_ShouldReturnInternalServerError() {
        // Arrange
        ShowtimeRequest request = new ShowtimeRequest(1L, 1L);
        Movie movie = createMovie(1L, "Test Movie", false);

        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(cinemaRoomRepository.findById(1L)).thenReturn(Optional.empty());

        // Act
        ResponseObject response = showtimeService.createShowtime(request);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.getStatusCode());
        assertTrue(response.getMessage().contains("Cinema room not found with ID: 1"));

        verify(movieRepository, times(1)).findById(1L);
        verify(cinemaRoomRepository, times(1)).findById(1L);
        verify(showtimeRepository, never()).save(any());
    }

    @Test
    void testCreateShowtime_WhenMovieAlreadyExistsInRoom_ShouldReturnConflict() {
        // Arrange
        ShowtimeRequest request = new ShowtimeRequest(1L, 1L);
        Movie movie = createMovie(1L, "Test Movie", false);
        CinemaRoom cinemaRoom = createCinemaRoom(1L, "Room 1");

        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(cinemaRoomRepository.findById(1L)).thenReturn(Optional.of(cinemaRoom));
        when(showtimeRepository.existsByMovieMovieIdAndCinemaRoomCinemaRoomIdAndDeletedFalse(1L, 1L))
                .thenReturn(true);

        // Act
        ResponseObject response = showtimeService.createShowtime(request);

        // Assert
        assertEquals(HttpStatus.CONFLICT.value(), response.getStatusCode());
        assertEquals("Movie already exists in this room", response.getMessage());

        verify(movieRepository, times(1)).findById(1L);
        verify(cinemaRoomRepository, times(1)).findById(1L);
        verify(showtimeRepository, times(1))
                .existsByMovieMovieIdAndCinemaRoomCinemaRoomIdAndDeletedFalse(1L, 1L);
        verify(showtimeRepository, never()).save(any());
    }

    @Test
    void testCreateShowtime_WhenValidRequest_ShouldCreateSuccessfully() {
        // Arrange
        ShowtimeRequest request = new ShowtimeRequest(1L, 1L);
        Movie movie = createMovie(1L, "Test Movie", false);
        CinemaRoom cinemaRoom = createCinemaRoom(1L, "Room 1");

        Showtime savedShowtime = Showtime.builder()
                .showTimeId(1L)
                .movie(movie)
                .cinemaRoom(cinemaRoom)
                .deleted(false)
                .build();

        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(cinemaRoomRepository.findById(1L)).thenReturn(Optional.of(cinemaRoom));
        when(showtimeRepository.existsByMovieMovieIdAndCinemaRoomCinemaRoomIdAndDeletedFalse(1L, 1L))
                .thenReturn(false);
        when(showtimeRepository.save(any(Showtime.class))).thenReturn(savedShowtime);

        // Act
        ResponseObject response = showtimeService.createShowtime(request);

        // Assert
        assertEquals(HttpStatus.CREATED.value(), response.getStatusCode());
        assertEquals("Showtime created successfully", response.getMessage());
        assertNotNull(response.getData());

        ShowtimeResponse showtimeResponse = (ShowtimeResponse) response.getData();
        assertEquals(1L, showtimeResponse.getShowtimeId());
        assertEquals(1L, showtimeResponse.getMovieId());
        assertEquals("Test Movie", showtimeResponse.getMovieTitle());
        assertEquals(1L, showtimeResponse.getCinemaRoomId());
        assertEquals("Room 1", showtimeResponse.getCinemaRoomName());
        assertFalse(showtimeResponse.isDeleted());

        verify(movieRepository, times(1)).findById(1L);
        verify(cinemaRoomRepository, times(1)).findById(1L);
        verify(showtimeRepository, times(1))
                .existsByMovieMovieIdAndCinemaRoomCinemaRoomIdAndDeletedFalse(1L, 1L);
        verify(showtimeRepository, times(1)).save(any(Showtime.class));
    }

    @Test
    void testCreateShowtime_WhenExceptionThrown_ShouldReturnInternalServerError() {
        // Arrange
        ShowtimeRequest request = new ShowtimeRequest(1L, 1L);

        when(movieRepository.findById(1L)).thenThrow(new RuntimeException("Database error"));

        // Act
        ResponseObject response = showtimeService.createShowtime(request);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.getStatusCode());
        assertTrue(response.getMessage().contains("Error creating showtime: Database error"));

        verify(movieRepository, times(1)).findById(1L);
    }

    // ============== GET SHOWTIME BY ID TESTS ==============

    @Test
    void testGetShowtimeById_WhenShowtimeNotFound_ShouldReturnInternalServerError() {
        // Arrange
        when(showtimeRepository.findById(1L)).thenReturn(Optional.empty());

        // Act
        ResponseObject response = showtimeService.getShowtimeById(1L);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.getStatusCode());
        assertTrue(response.getMessage().contains("Showtime not found with ID: 1"));

        verify(showtimeRepository, times(1)).findById(1L);
    }

    @Test
    void testGetShowtimeById_WhenShowtimeIsDeleted_ShouldReturnNotFound() {
        // Arrange
        Movie movie = createMovie(1L, "Test Movie", false);
        CinemaRoom cinemaRoom = createCinemaRoom(1L, "Room 1");
        Showtime deletedShowtime = createShowtime(1L, movie, cinemaRoom, true);

        when(showtimeRepository.findById(1L)).thenReturn(Optional.of(deletedShowtime));

        // Act
        ResponseObject response = showtimeService.getShowtimeById(1L);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND.value(), response.getStatusCode());
        assertEquals("Showtime not found", response.getMessage());

        verify(showtimeRepository, times(1)).findById(1L);
    }

    @Test
    void testGetShowtimeById_WhenShowtimeExists_ShouldReturnSuccessfully() {
        // Arrange
        Movie movie = createMovie(1L, "Test Movie", false);
        CinemaRoom cinemaRoom = createCinemaRoom(1L, "Room 1");
        Showtime showtime = createShowtime(1L, movie, cinemaRoom, false);

        when(showtimeRepository.findById(1L)).thenReturn(Optional.of(showtime));

        // Act
        ResponseObject response = showtimeService.getShowtimeById(1L);

        // Assert
        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
        assertEquals("Showtime retrieved successfully", response.getMessage());
        assertNotNull(response.getData());

        ShowtimeResponse showtimeResponse = (ShowtimeResponse) response.getData();
        assertEquals(1L, showtimeResponse.getShowtimeId());
        assertEquals(1L, showtimeResponse.getMovieId());
        assertEquals("Test Movie", showtimeResponse.getMovieTitle());
        assertEquals(1L, showtimeResponse.getCinemaRoomId());
        assertEquals("Room 1", showtimeResponse.getCinemaRoomName());
        assertFalse(showtimeResponse.isDeleted());

        verify(showtimeRepository, times(1)).findById(1L);
    }

    @Test
    void testGetShowtimeById_WhenExceptionThrown_ShouldReturnInternalServerError() {
        // Arrange
        when(showtimeRepository.findById(1L)).thenThrow(new RuntimeException("Database error"));

        // Act
        ResponseObject response = showtimeService.getShowtimeById(1L);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.getStatusCode());
        assertTrue(response.getMessage().contains("Error retrieving showtime: Database error"));

        verify(showtimeRepository, times(1)).findById(1L);
    }

    // ============== GET ALL SHOWTIMES TESTS ==============

    @Test
    void testGetAllShowtimes_WhenNoShowtimes_ShouldReturnEmptyList() {
        // Arrange
        when(showtimeRepository.findByDeletedFalse()).thenReturn(Collections.emptyList());

        // Act
        ResponseObject response = showtimeService.getAllShowtimes();

        // Assert
        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
        assertEquals("Showtimes retrieved successfully", response.getMessage());
        assertNotNull(response.getData());

        @SuppressWarnings("unchecked")
        List<ShowtimeResponse> showtimes = (List<ShowtimeResponse>) response.getData();
        assertTrue(showtimes.isEmpty());

        verify(showtimeRepository, times(1)).findByDeletedFalse();
    }

    @Test
    void testGetAllShowtimes_WhenShowtimesExist_ShouldReturnAllShowtimes() {
        // Arrange
        Movie movie1 = createMovie(1L, "Movie 1", false);
        Movie movie2 = createMovie(2L, "Movie 2", false);
        CinemaRoom room1 = createCinemaRoom(1L, "Room 1");
        CinemaRoom room2 = createCinemaRoom(2L, "Room 2");

        Showtime showtime1 = createShowtime(1L, movie1, room1, false);
        Showtime showtime2 = createShowtime(2L, movie2, room2, false);

        when(showtimeRepository.findByDeletedFalse()).thenReturn(Arrays.asList(showtime1, showtime2));

        // Act
        ResponseObject response = showtimeService.getAllShowtimes();

        // Assert
        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
        assertEquals("Showtimes retrieved successfully", response.getMessage());
        assertNotNull(response.getData());

        @SuppressWarnings("unchecked")
        List<ShowtimeResponse> showtimes = (List<ShowtimeResponse>) response.getData();
        assertEquals(2, showtimes.size());

        ShowtimeResponse response1 = showtimes.get(0);
        assertEquals(1L, response1.getShowtimeId());
        assertEquals("Movie 1", response1.getMovieTitle());
        assertEquals("Room 1", response1.getCinemaRoomName());

        ShowtimeResponse response2 = showtimes.get(1);
        assertEquals(2L, response2.getShowtimeId());
        assertEquals("Movie 2", response2.getMovieTitle());
        assertEquals("Room 2", response2.getCinemaRoomName());

        verify(showtimeRepository, times(1)).findByDeletedFalse();
    }

    @Test
    void testGetAllShowtimes_WhenExceptionThrown_ShouldReturnInternalServerError() {
        // Arrange
        when(showtimeRepository.findByDeletedFalse()).thenThrow(new RuntimeException("Database error"));

        // Act
        ResponseObject response = showtimeService.getAllShowtimes();

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.getStatusCode());
        assertTrue(response.getMessage().contains("Error retrieving showtimes: Database error"));

        verify(showtimeRepository, times(1)).findByDeletedFalse();
    }

    // ============== GET SHOWTIMES BY MOVIE ID TESTS ==============

    @Test
    void testGetShowtimesByMovieId_WhenNoShowtimes_ShouldReturnEmptyList() {
        // Arrange
        when(showtimeRepository.findByMovieMovieIdAndDeletedFalse(1L)).thenReturn(Collections.emptyList());

        // Act
        ResponseObject response = showtimeService.getShowtimesByMovieId(1L);

        // Assert
        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
        assertEquals("Showtimes for movie retrieved successfully", response.getMessage());
        assertNotNull(response.getData());

        @SuppressWarnings("unchecked")
        List<ShowtimeResponse> showtimes = (List<ShowtimeResponse>) response.getData();
        assertTrue(showtimes.isEmpty());

        verify(showtimeRepository, times(1)).findByMovieMovieIdAndDeletedFalse(1L);
    }

    @Test
    void testGetShowtimesByMovieId_WhenShowtimesExist_ShouldReturnShowtimes() {
        // Arrange
        Movie movie = createMovie(1L, "Test Movie", false);
        CinemaRoom room1 = createCinemaRoom(1L, "Room 1");
        CinemaRoom room2 = createCinemaRoom(2L, "Room 2");

        Showtime showtime1 = createShowtime(1L, movie, room1, false);
        Showtime showtime2 = createShowtime(2L, movie, room2, false);

        when(showtimeRepository.findByMovieMovieIdAndDeletedFalse(1L))
                .thenReturn(Arrays.asList(showtime1, showtime2));

        // Act
        ResponseObject response = showtimeService.getShowtimesByMovieId(1L);

        // Assert
        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
        assertEquals("Showtimes for movie retrieved successfully", response.getMessage());
        assertNotNull(response.getData());

        @SuppressWarnings("unchecked")
        List<ShowtimeResponse> showtimes = (List<ShowtimeResponse>) response.getData();
        assertEquals(2, showtimes.size());

        showtimes.forEach(st -> {
            assertEquals(1L, st.getMovieId());
            assertEquals("Test Movie", st.getMovieTitle());
        });

        verify(showtimeRepository, times(1)).findByMovieMovieIdAndDeletedFalse(1L);
    }

    @Test
    void testGetShowtimesByMovieId_WhenExceptionThrown_ShouldReturnInternalServerError() {
        // Arrange
        when(showtimeRepository.findByMovieMovieIdAndDeletedFalse(1L))
                .thenThrow(new RuntimeException("Database error"));

        // Act
        ResponseObject response = showtimeService.getShowtimesByMovieId(1L);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.getStatusCode());
        assertTrue(response.getMessage().contains("Error retrieving showtimes for movie: Database error"));

        verify(showtimeRepository, times(1)).findByMovieMovieIdAndDeletedFalse(1L);
    }

    // ============== GET SHOWTIMES BY CINEMA ROOM ID TESTS ==============

    @Test
    void testGetShowtimesByCinemaRoomId_WhenNoShowtimes_ShouldReturnEmptyList() {
        // Arrange
        when(showtimeRepository.findByCinemaRoomCinemaRoomIdAndDeletedFalse(1L))
                .thenReturn(Collections.emptyList());

        // Act
        ResponseObject response = showtimeService.getShowtimesByCinemaRoomId(1L);

        // Assert
        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
        assertEquals("Showtimes for cinema room retrieved successfully", response.getMessage());
        assertNotNull(response.getData());

        @SuppressWarnings("unchecked")
        List<ShowtimeResponse> showtimes = (List<ShowtimeResponse>) response.getData();
        assertTrue(showtimes.isEmpty());

        verify(showtimeRepository, times(1)).findByCinemaRoomCinemaRoomIdAndDeletedFalse(1L);
    }

    @Test
    void testGetShowtimesByCinemaRoomId_WhenShowtimesExist_ShouldReturnShowtimes() {
        // Arrange
        Movie movie1 = createMovie(1L, "Movie 1", false);
        Movie movie2 = createMovie(2L, "Movie 2", false);
        CinemaRoom room = createCinemaRoom(1L, "Room 1");

        Showtime showtime1 = createShowtime(1L, movie1, room, false);
        Showtime showtime2 = createShowtime(2L, movie2, room, false);

        when(showtimeRepository.findByCinemaRoomCinemaRoomIdAndDeletedFalse(1L))
                .thenReturn(Arrays.asList(showtime1, showtime2));

        // Act
        ResponseObject response = showtimeService.getShowtimesByCinemaRoomId(1L);

        // Assert
        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
        assertEquals("Showtimes for cinema room retrieved successfully", response.getMessage());
        assertNotNull(response.getData());

        @SuppressWarnings("unchecked")
        List<ShowtimeResponse> showtimes = (List<ShowtimeResponse>) response.getData();
        assertEquals(2, showtimes.size());

        showtimes.forEach(st -> {
            assertEquals(1L, st.getCinemaRoomId());
            assertEquals("Room 1", st.getCinemaRoomName());
        });

        verify(showtimeRepository, times(1)).findByCinemaRoomCinemaRoomIdAndDeletedFalse(1L);
    }

    @Test
    void testGetShowtimesByCinemaRoomId_WhenExceptionThrown_ShouldReturnInternalServerError() {
        // Arrange
        when(showtimeRepository.findByCinemaRoomCinemaRoomIdAndDeletedFalse(1L))
                .thenThrow(new RuntimeException("Database error"));

        // Act
        ResponseObject response = showtimeService.getShowtimesByCinemaRoomId(1L);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.getStatusCode());
        assertTrue(response.getMessage().contains("Error retrieving showtimes for cinema room: Database error"));

        verify(showtimeRepository, times(1)).findByCinemaRoomCinemaRoomIdAndDeletedFalse(1L);
    }

    // ============== DELETE SHOWTIME TESTS ==============

    @Test
    void testDeleteShowtime_WhenShowtimeNotFound_ShouldReturnInternalServerError() {
        // Arrange
        when(showtimeRepository.findById(1L)).thenReturn(Optional.empty());

        // Act
        ResponseObject response = showtimeService.deleteShowtime(1L);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.getStatusCode());
        assertTrue(response.getMessage().contains("Showtime not found with ID: 1"));

        verify(showtimeRepository, times(1)).findById(1L);
        verify(showtimeRepository, never()).save(any());
    }

    @Test
    void testDeleteShowtime_WhenHasFutureBookings_ShouldReturnConflict() {
        // Arrange
        Movie movie = createMovie(1L, "Test Movie", false);
        CinemaRoom room = createCinemaRoom(1L, "Room 1");
        Showtime showtime = createShowtime(1L, movie, room, false);

        // Create showtime detail with future end time and has tickets
        ShowtimeDetail futureDetail = createShowtimeDetail(1L, LocalDateTime.now().plusDays(1));
        showtime.getShowtimeDetails().add(futureDetail);

        Ticket ticket = new Ticket(); // Non-empty tickets list

        when(showtimeRepository.findById(1L)).thenReturn(Optional.of(showtime));
        when(ticketRepository.findByShowtimeDetail(futureDetail)).thenReturn(Arrays.asList(ticket));

        // Act
        ResponseObject response = showtimeService.deleteShowtime(1L);

        // Assert
        assertEquals(HttpStatus.CONFLICT.value(), response.getStatusCode());
        assertEquals("Cannot delete showtime with future bookings", response.getMessage());

        verify(showtimeRepository, times(1)).findById(1L);
        verify(ticketRepository, times(1)).findByShowtimeDetail(futureDetail);
        verify(showtimeRepository, never()).save(any());
    }

    @Test
    void testDeleteShowtime_WhenNoFutureBookings_ShouldDeleteSuccessfully() {
        // Arrange
        Movie movie = createMovie(1L, "Test Movie", false);
        CinemaRoom room = createCinemaRoom(1L, "Room 1");
        Showtime showtime = createShowtime(1L, movie, room, false);

        // Create showtime detail with future end time but no tickets
        ShowtimeDetail futureDetail = createShowtimeDetail(1L, LocalDateTime.now().plusDays(1));
        showtime.getShowtimeDetails().add(futureDetail);

        when(showtimeRepository.findById(1L)).thenReturn(Optional.of(showtime));
        when(ticketRepository.findByShowtimeDetail(futureDetail)).thenReturn(Collections.emptyList());

        // Act
        ResponseObject response = showtimeService.deleteShowtime(1L);

        // Assert
        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
        assertEquals("Showtime deleted successfully", response.getMessage());
        assertTrue(showtime.isDeleted());

        verify(showtimeRepository, times(1)).findById(1L);
        verify(ticketRepository, times(1)).findByShowtimeDetail(futureDetail);
        verify(showtimeRepository, times(1)).save(showtime);
    }

    @Test
    void testDeleteShowtime_WhenHasPastDetailsOnly_ShouldDeleteSuccessfully() {
        // Arrange
        Movie movie = createMovie(1L, "Test Movie", false);
        CinemaRoom room = createCinemaRoom(1L, "Room 1");
        Showtime showtime = createShowtime(1L, movie, room, false);

        // Create showtime detail with past end time
        ShowtimeDetail pastDetail = createShowtimeDetail(1L, LocalDateTime.now().minusDays(1));
        showtime.getShowtimeDetails().add(pastDetail);

        when(showtimeRepository.findById(1L)).thenReturn(Optional.of(showtime));

        // Act
        ResponseObject response = showtimeService.deleteShowtime(1L);

        // Assert
        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
        assertEquals("Showtime deleted successfully", response.getMessage());
        assertTrue(showtime.isDeleted());

        verify(showtimeRepository, times(1)).findById(1L);
        verify(showtimeRepository, times(1)).save(showtime);
        verify(ticketRepository, never()).findByShowtimeDetail(any()); // Should not check past details
    }

    @Test
    void testDeleteShowtime_WhenNoShowtimeDetails_ShouldDeleteSuccessfully() {
        // Arrange
        Movie movie = createMovie(1L, "Test Movie", false);
        CinemaRoom room = createCinemaRoom(1L, "Room 1");
        Showtime showtime = createShowtime(1L, movie, room, false);
        // No showtime details

        when(showtimeRepository.findById(1L)).thenReturn(Optional.of(showtime));

        // Act
        ResponseObject response = showtimeService.deleteShowtime(1L);

        // Assert
        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
        assertEquals("Showtime deleted successfully", response.getMessage());
        assertTrue(showtime.isDeleted());

        verify(showtimeRepository, times(1)).findById(1L);
        verify(showtimeRepository, times(1)).save(showtime);
    }

    @Test
    void testDeleteShowtime_WhenHasDeletedShowtimeDetails_ShouldDeleteSuccessfully() {
        // Arrange
        Movie movie = createMovie(1L, "Test Movie", false);
        CinemaRoom room = createCinemaRoom(1L, "Room 1");
        Showtime showtime = createShowtime(1L, movie, room, false);

        // Create deleted showtime detail (should be ignored)
        ShowtimeDetail deletedDetail = createShowtimeDetail(1L, LocalDateTime.now().plusDays(1));
        deletedDetail.setDeleted(true);
        showtime.getShowtimeDetails().add(deletedDetail);

        when(showtimeRepository.findById(1L)).thenReturn(Optional.of(showtime));

        // Act
        ResponseObject response = showtimeService.deleteShowtime(1L);

        // Assert
        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
        assertEquals("Showtime deleted successfully", response.getMessage());
        assertTrue(showtime.isDeleted());

        verify(showtimeRepository, times(1)).findById(1L);
        verify(showtimeRepository, times(1)).save(showtime);
        verify(ticketRepository, never()).findByShowtimeDetail(any()); // Should not check deleted details
    }

    @Test
    void testDeleteShowtime_WhenExceptionThrown_ShouldReturnInternalServerError() {
        // Arrange
        when(showtimeRepository.findById(1L)).thenThrow(new RuntimeException("Database error"));

        // Act
        ResponseObject response = showtimeService.deleteShowtime(1L);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.getStatusCode());
        assertTrue(response.getMessage().contains("Error deleting showtime: Database error"));

        verify(showtimeRepository, times(1)).findById(1L);
    }

    // ============== HELPER METHODS ==============

    private Movie createMovie(Long id, String title, boolean deleted) {
        Movie movie = Movie.builder()
                .movieId(id)
                .title(title)
                .deleted(deleted)
                .build();
        return movie;
    }

    private CinemaRoom createCinemaRoom(Long id, String roomName) {
        CinemaRoom room = CinemaRoom.builder()
                .cinemaRoomId(id)
                .roomName(roomName)
                .build();
        return room;
    }

    private Showtime createShowtime(Long id, Movie movie, CinemaRoom room, boolean deleted) {
        Showtime showtime = Showtime.builder()
                .showTimeId(id)
                .movie(movie)
                .cinemaRoom(room)
                .deleted(deleted)
                .showtimeDetails(new ArrayList<>())
                .build();
        return showtime;
    }

    private ShowtimeDetail createShowtimeDetail(Long id, LocalDateTime endTime) {
        ShowtimeDetail detail = ShowtimeDetail.builder()
                .showtimeDetailId(id)
                .endTime(endTime)
                .deleted(false)
                .build();
        return detail;
    }
}
