 package com.group5.movietheater.controller;

 import com.fasterxml.jackson.databind.ObjectMapper;
 import com.group5.movietheater.dto.request.ShowtimeRequest;
 import com.group5.movietheater.dto.response.ResponseObject;
 import com.group5.movietheater.service.ShowtimeGeneratorService;
 import com.group5.movietheater.service.ShowtimeService;
 import org.junit.jupiter.api.BeforeEach;
 import org.junit.jupiter.api.Test;
 import org.mockito.InjectMocks;
 import org.mockito.Mock;
 import org.mockito.MockitoAnnotations;
 import org.springframework.http.HttpStatus;
 import org.springframework.http.MediaType;
 import org.springframework.test.web.servlet.MockMvc;
 import org.springframework.test.web.servlet.setup.MockMvcBuilders;

 import static org.mockito.ArgumentMatchers.*;
 import static org.mockito.Mockito.*;
 import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
 import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

 public class ShowtimeControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ShowtimeService showtimeService;

    @Mock
    private ShowtimeGeneratorService showtimeGeneratorService;

    @InjectMocks
    private ShowtimeController showtimeController;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(showtimeController).build();
    }

    @Test
    void testCreateShowtime_Success() throws Exception {
        // Arrange
        ShowtimeRequest request = new ShowtimeRequest();
        request.setMovieId(1L);
        request.setCinemaRoomId(1L);

        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Showtime created successfully",
 null);
        when(showtimeService.createShowtime(any(ShowtimeRequest.class))).thenReturn(responseObject);

        // Act & Assert
        mockMvc.perform(post("/api/showtimes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Showtime created successfully"));

        verify(showtimeService, times(1)).createShowtime(any(ShowtimeRequest.class));
    }

    @Test
    void testGetShowtime_Success() throws Exception {
        // Arrange
        Long showtimeId = 1L;
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Showtime retrieved successfully",
 null);
        when(showtimeService.getShowtimeById(anyLong())).thenReturn(responseObject);

        // Act & Assert
        mockMvc.perform(get("/api/showtimes/{id}", showtimeId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Showtime retrieved successfully"));

        verify(showtimeService, times(1)).getShowtimeById(showtimeId);
    }

    @Test
    void testGetAllShowtimes_Success() throws Exception {
        // Arrange
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "All showtimes retrieved successfully", null);
        when(showtimeService.getAllShowtimes()).thenReturn(responseObject);

        // Act & Assert
        mockMvc.perform(get("/api/showtimes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("All showtimes retrieved successfully"));

        verify(showtimeService, times(1)).getAllShowtimes();
    }

    @Test
    void testGetShowtimesByMovieId_Success() throws Exception {
        // Arrange
        Long movieId = 1L;
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Showtimes for movie retrieved successfully", null);
        when(showtimeService.getShowtimesByMovieId(anyLong())).thenReturn(responseObject);

        // Act & Assert
        mockMvc.perform(get("/api/showtimes/movie/{movieId}", movieId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Showtimes for movie retrieved successfully"));

        verify(showtimeService, times(1)).getShowtimesByMovieId(movieId);
    }

    @Test
    void testGetShowtimesByCinemaRoomId_Success() throws Exception {
        // Arrange
        Long cinemaRoomId = 1L;
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Showtimes for cinema room retrieved successfully", null);
        when(showtimeService.getShowtimesByCinemaRoomId(anyLong())).thenReturn(responseObject);

        // Act & Assert
        mockMvc.perform(get("/api/showtimes/cinema-room/{cinemaRoomId}", cinemaRoomId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Showtimes for cinema room retrieved successfully"));

        verify(showtimeService, times(1)).getShowtimesByCinemaRoomId(cinemaRoomId);
    }

    @Test
    void testDeleteShowtime_Success() throws Exception {
        // Arrange
        Long showtimeId = 1L;
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Showtime deleted successfully",
 null);
        when(showtimeService.deleteShowtime(anyLong())).thenReturn(responseObject);

        // Act & Assert
        mockMvc.perform(delete("/api/showtimes/{id}", showtimeId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Showtime deleted successfully"));

        verify(showtimeService, times(1)).deleteShowtime(showtimeId);
    }

    @Test
    void testCreateShowtime_ValidationFailure() throws Exception {
        // Arrange
        ShowtimeRequest request = new ShowtimeRequest();
        // Missing required fields

        // Act & Assert
        mockMvc.perform(post("/api/showtimes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(showtimeService, never()).createShowtime(any(ShowtimeRequest.class));
    }
 }
