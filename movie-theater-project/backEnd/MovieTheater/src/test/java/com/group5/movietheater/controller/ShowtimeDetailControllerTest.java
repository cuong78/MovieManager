 package com.group5.movietheater.controller;

 import com.fasterxml.jackson.databind.ObjectMapper;
 import com.group5.movietheater.dto.request.ShowtimeDetailRequest;
 import com.group5.movietheater.dto.response.ResponseObject;
 import com.group5.movietheater.service.ShowtimeDetailService;
 import org.junit.jupiter.api.BeforeEach;
 import org.junit.jupiter.api.Test;
 import org.mockito.InjectMocks;
 import org.mockito.Mock;
 import org.mockito.MockitoAnnotations;
 import org.springframework.format.annotation.DateTimeFormat;
 import org.springframework.http.HttpStatus;
 import org.springframework.http.MediaType;
 import org.springframework.test.web.servlet.MockMvc;
 import org.springframework.test.web.servlet.setup.MockMvcBuilders;

 import java.time.LocalDate;
 import java.util.ArrayList;
 import java.util.HashMap;
 import java.util.List;
 import java.util.Map;

 import static org.mockito.ArgumentMatchers.*;
 import static org.mockito.Mockito.*;
 import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
 import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

 public class ShowtimeDetailControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ShowtimeDetailService showtimeDetailService;

    @InjectMocks
    private ShowtimeDetailController showtimeDetailController;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(showtimeDetailController).build();
    }

    @Test
    void testCreateShowtimeDetail_Success() throws Exception {
        // Arrange
        Long showtimeId = 1L;
        ShowtimeDetailRequest request = new ShowtimeDetailRequest();
        // Set necessary fields in request

        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Showtime detail created successfully", null);
        when(showtimeDetailService.createShowtimeDetail(any(ShowtimeDetailRequest.class),
 anyLong())).thenReturn(responseObject);

        // Act & Assert
        mockMvc.perform(post("/api/showtime-details/{id}", showtimeId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Showtime detail created successfully"));

        verify(showtimeDetailService, times(1)).createShowtimeDetail(any(ShowtimeDetailRequest.class),
 eq(showtimeId));
    }

    @Test
    void testGetShowtimeDetail_Success() throws Exception {
        // Arrange
        Long showtimeDetailId = 1L;
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Showtime detail retrieved successfully", null);
        when(showtimeDetailService.getShowtimeDetailById(anyLong())).thenReturn(responseObject);

        // Act & Assert
        mockMvc.perform(get("/api/showtime-details/{id}", showtimeDetailId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Showtime detail retrieved successfully"));

        verify(showtimeDetailService, times(1)).getShowtimeDetailById(showtimeDetailId);
    }

    @Test
    void testDeleteShowtimeDetail_Success() throws Exception {
        // Arrange
        Long showtimeDetailId = 1L;
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Showtime detail deleted successfully", null);
        when(showtimeDetailService.deleteShowtimeDetail(anyLong())).thenReturn(responseObject);

        // Act & Assert
        mockMvc.perform(delete("/api/showtime-details/{id}", showtimeDetailId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Showtime detail deleted successfully"));

        verify(showtimeDetailService, times(1)).deleteShowtimeDetail(showtimeDetailId);
    }

    @Test
    void testGetSeatsForShowtimeDetail_Success() throws Exception {
        // Arrange
        Long showtimeDetailId = 1L;
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Seats retrieved successfully",
 null);
        when(showtimeDetailService.getSeatsForShowtimeDetail(anyLong())).thenReturn(responseObject);

        // Act & Assert
        mockMvc.perform(get("/api/showtime-details/{id}/seats", showtimeDetailId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Seats retrieved successfully"));

        verify(showtimeDetailService, times(1)).getSeatsForShowtimeDetail(showtimeDetailId);
    }

    @Test
    void testGetAllShowtimeDetails_Success() throws Exception {
        // Arrange
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "All showtime details retrieved successfully", null);
        when(showtimeDetailService.getAllShowtimeDetails()).thenReturn(responseObject);

        // Act & Assert
        mockMvc.perform(get("/api/showtime-details"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("All showtime details retrieved successfully"));

        verify(showtimeDetailService, times(1)).getAllShowtimeDetails();
    }

    @Test
    void testGetShowtimeDetailsByMovieId_Success() throws Exception {
        // Arrange
        Long movieId = 1L;
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Showtime details by movie retrieved successfully", null);
        when(showtimeDetailService.getShowtimeDetailsByMovieId(anyLong())).thenReturn(responseObject);

        // Act & Assert
        mockMvc.perform(get("/api/showtime-details/movie/{movieId}", movieId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Showtime details by movie retrieved successfully"));

        verify(showtimeDetailService, times(1)).getShowtimeDetailsByMovieId(movieId);
    }

    @Test
    void testGetShowtimeDetailsByCinemaRoomId_Success() throws Exception {
        // Arrange
        Long cinemaRoomId = 1L;
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Showtime details by cinema room retrieved successfully", null);
        when(showtimeDetailService.getShowtimeDetailsByCinemaRoomId(anyLong())).thenReturn(responseObject);

        // Act & Assert
        mockMvc.perform(get("/api/showtime-details/cinema-room/{cinemaRoomId}", cinemaRoomId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Showtime details by cinema room retrieved successfully"));

        verify(showtimeDetailService, times(1)).getShowtimeDetailsByCinemaRoomId(cinemaRoomId);
    }

    @Test
    void testGetShowtimeDetailsByDate_Success() throws Exception {
        // Arrange
        LocalDate date = LocalDate.of(2023, 1, 1);
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Showtime details by date retrieved successfully", null);
        when(showtimeDetailService.getShowtimeDetailsByDate(any(LocalDate.class))).thenReturn(responseObject);

        // Act & Assert
        mockMvc.perform(get("/api/showtime-details/date/{date}", "2023-01-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Showtime details by date retrieved successfully"));

        verify(showtimeDetailService, times(1)).getShowtimeDetailsByDate(date);
    }

    @Test
    void testGetShowtimeDetailsByRoomAndDate_Success() throws Exception {
        // Arrange
        Long cinemaRoomId = 1L;
        LocalDate date = LocalDate.of(2023, 1, 1);
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Showtime details by room and date retrieved successfully", null);
        when(showtimeDetailService.getShowtimeDetailsByRoomAndDate(anyLong(),
 any(LocalDate.class))).thenReturn(responseObject);

        // Act & Assert
        mockMvc.perform(get("/api/showtime-details/room/{cinemaRoomId}/date/{date}", cinemaRoomId, "2023-01-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Showtime details by room and date retrieved successfully"));

        verify(showtimeDetailService, times(1)).getShowtimeDetailsByRoomAndDate(cinemaRoomId, date);
    }
 }
