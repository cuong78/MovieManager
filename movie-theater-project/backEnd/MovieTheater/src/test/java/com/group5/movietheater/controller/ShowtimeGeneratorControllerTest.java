 package com.group5.movietheater.controller;

 import com.fasterxml.jackson.databind.ObjectMapper;
 import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
 import com.group5.movietheater.dto.request.ShowtimeGeneratorRequest;
 import com.group5.movietheater.dto.response.ResponseObject;
 import com.group5.movietheater.dto.response.ShowtimeGeneratorResponse;
 import com.group5.movietheater.repository.ShowtimeDetailRepository;
 import com.group5.movietheater.service.ShowtimeGeneratorService;
 import org.junit.jupiter.api.BeforeEach;
 import org.junit.jupiter.api.Test;
 import org.mockito.InjectMocks;
 import org.mockito.Mock;
 import org.mockito.MockitoAnnotations;
 import org.springframework.http.HttpStatus;
 import org.springframework.http.MediaType;
 import org.springframework.test.web.servlet.MockMvc;
 import org.springframework.test.web.servlet.setup.MockMvcBuilders;

 import java.math.BigDecimal;
 import java.time.LocalDate;
 import java.time.LocalDateTime;
 import java.util.Arrays;
 import java.util.HashMap;
 import java.util.List;
 import java.util.Map;

 import static org.mockito.ArgumentMatchers.*;
 import static org.mockito.Mockito.*;
 import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
 import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

 public class ShowtimeGeneratorControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ShowtimeGeneratorService showtimeGeneratorService;

    @Mock
    private ShowtimeDetailRepository showtimeDetailRepository;

    @InjectMocks
    private ShowtimeGeneratorController showtimeGeneratorController;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(showtimeGeneratorController).build();
        objectMapper.registerModule(new JavaTimeModule()); // For handling LocalDate serialization
    }

    @Test
    void testGenerateShowtimes_Success() throws Exception {
        // Arrange
        ShowtimeGeneratorRequest request = ShowtimeGeneratorRequest.builder()
                .movieIds(Arrays.asList(1L, 2L))
                .dates(Arrays.asList(LocalDate.now(), LocalDate.now().plusDays(1)))
                .basePrice(new BigDecimal("100000"))
                .build();

        ShowtimeGeneratorResponse generatorResponse = ShowtimeGeneratorResponse.builder()
                .totalShowtimesGenerated(4)
                .existingShowtimesSkipped(0L)
                .showtimesPerDate(new HashMap<>())
                .showtimesPerMovie(new HashMap<>())
                .warnings(Arrays.asList())
                .build();

        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Showtimes generated successfully",
 generatorResponse);


 when(showtimeGeneratorService.generateShowtimes(any(ShowtimeGeneratorRequest.class))).thenReturn(responseObject);
        when(showtimeDetailRepository.countByMovieIdsAndDates(anyList(), any(LocalDateTime.class),
 any(LocalDateTime.class))).thenReturn(0L);

        // Act & Assert
        mockMvc.perform(post("/api/showtimes/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Showtimes generated successfully"))
                .andExpect(jsonPath("$.data.totalShowtimesGenerated").value(4))
                .andExpect(jsonPath("$.data.existingShowtimesSkipped").value(0));

        verify(showtimeGeneratorService, times(1)).generateShowtimes(any(ShowtimeGeneratorRequest.class));
    }

    @Test
    void testGenerateShowtimes_WithExistingShowtimes() throws Exception {
        // Arrange
        ShowtimeGeneratorRequest request = ShowtimeGeneratorRequest.builder()
                .movieIds(Arrays.asList(1L, 2L))
                .dates(Arrays.asList(LocalDate.now(), LocalDate.now().plusDays(1)))
                .basePrice(new BigDecimal("100000"))
                .build();

        ShowtimeGeneratorResponse generatorResponse = ShowtimeGeneratorResponse.builder()
                .totalShowtimesGenerated(2)
                .existingShowtimesSkipped(2L) // Will be set by controller
                .showtimesPerDate(new HashMap<>())
                .showtimesPerMovie(new HashMap<>())
                .warnings(Arrays.asList())
                .build();

        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Showtimes generated successfully",
 generatorResponse);


 when(showtimeGeneratorService.generateShowtimes(any(ShowtimeGeneratorRequest.class))).thenReturn(responseObject);
        when(showtimeDetailRepository.countByMovieIdsAndDates(anyList(), any(LocalDateTime.class),
 any(LocalDateTime.class))).thenReturn(1L);

        // Act & Assert
        mockMvc.perform(post("/api/showtimes/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Showtimes generated successfully"))
                .andExpect(jsonPath("$.data.totalShowtimesGenerated").value(2))
                .andExpect(jsonPath("$.data.existingShowtimesSkipped").value(2)); // 1L for each date in the list

        verify(showtimeGeneratorService, times(1)).generateShowtimes(any(ShowtimeGeneratorRequest.class));
    }

    @Test
    void testGenerateShowtimes_ValidationFailure() throws Exception {
        // Arrange
        ShowtimeGeneratorRequest request = ShowtimeGeneratorRequest.builder()
                // Missing required fields
                .build();

        // Act & Assert
        mockMvc.perform(post("/api/showtimes/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(showtimeGeneratorService, never()).generateShowtimes(any(ShowtimeGeneratorRequest.class));
    }

    @Test
    void testGenerateShowtimes_ServiceError() throws Exception {
        // Arrange
        ShowtimeGeneratorRequest request = ShowtimeGeneratorRequest.builder()
                .movieIds(Arrays.asList(1L, 2L))
                .dates(Arrays.asList(LocalDate.now(), LocalDate.now().plusDays(1)))
                .basePrice(new BigDecimal("100000"))
                .build();

        ResponseObject responseObject = new ResponseObject(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Error generating showtimes", null);


 when(showtimeGeneratorService.generateShowtimes(any(ShowtimeGeneratorRequest.class))).thenReturn(responseObject);
        when(showtimeDetailRepository.countByMovieIdsAndDates(anyList(), any(LocalDateTime.class),
 any(LocalDateTime.class))).thenReturn(0L);

        // Act & Assert
        mockMvc.perform(post("/api/showtimes/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.INTERNAL_SERVER_ERROR.value()))
                .andExpect(jsonPath("$.message").value("Error generating showtimes"));

        verify(showtimeGeneratorService, times(1)).generateShowtimes(any(ShowtimeGeneratorRequest.class));
    }
 }
