 package com.group5.movietheater.controller;

 import com.fasterxml.jackson.databind.ObjectMapper;
 import com.group5.movietheater.dto.request.CinemaRoomRequest;
 import com.group5.movietheater.dto.response.ResponseObject;
 import com.group5.movietheater.service.CinemaRoomService;
 import org.junit.jupiter.api.BeforeEach;
 import org.junit.jupiter.api.Test;
 import org.mockito.InjectMocks;
 import org.mockito.Mock;
 import org.mockito.MockitoAnnotations;
 import org.springframework.http.HttpStatus;
 import org.springframework.http.MediaType;
 import org.springframework.http.ResponseEntity;
 import org.springframework.test.web.servlet.MockMvc;
 import org.springframework.test.web.servlet.setup.MockMvcBuilders;

 import static org.mockito.ArgumentMatchers.any;
 import static org.mockito.ArgumentMatchers.eq;
 import static org.mockito.Mockito.when;
 import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
 import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
 import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

 public class CinemaRoomControllerTest {

    private MockMvc mockMvc;

    @Mock
    private CinemaRoomService cinemaRoomService;

    @InjectMocks
    private CinemaRoomController cinemaRoomController;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(cinemaRoomController).build();
    }


    @Test
    void testGetAllCinemaRooms() throws Exception {

        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Successfully retrieved all cinema rooms", null);
        when(cinemaRoomService.getAllCinemaRooms()).thenReturn(ResponseEntity.ok(responseObject));
        // Act & Assert
        mockMvc.perform(get("/api/cinema-room")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Successfully retrieved all cinema rooms"));
    }

    @Test
    void testCreateCinemaRoom() throws Exception {
        // Arrange
        CinemaRoomRequest request = new CinemaRoomRequest();
        request.setRoomName("Test Room");
        request.setScreenType("STANDARD");
        request.setSeatHang("10");
        request.setSeatCot("10");

        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Cinema room created successfully",
 null);

 when(cinemaRoomService.createCinemaRoom(any(CinemaRoomRequest.class))).thenReturn(ResponseEntity.ok(responseObject));

        // Act & Assert
        mockMvc.perform(post("/api/cinema-room")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Cinema room created successfully"));
    }

    @Test
    void testGetCinemaRoomById() throws Exception {
        // Arrange
        Long roomId = 1L;
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Successfully retrieved cinema room", null);
        when(cinemaRoomService.getCinemaRoomById(roomId)).thenReturn(ResponseEntity.ok(responseObject));

        // Act & Assert
        mockMvc.perform(get("/api/cinema-room/{id}", roomId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Successfully retrieved cinema room"));
    }

    @Test
    void testGetDetailById() throws Exception {
        // Arrange
        Long roomId = 1L;
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Retrieved seat details successfully", null);
        when(cinemaRoomService.getCinemaRoomDetailById(roomId)).thenReturn(ResponseEntity.ok(responseObject));

        // Act & Assert
        mockMvc.perform(get("/api/cinema-room/detail/{id}", roomId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Retrieved seat details successfully"));
    }

    @Test
    void testGetCinemaRoomPageCount() throws Exception {
        // Arrange
        int size = 10;
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Total pages for cinema rooms", 3);
        when(cinemaRoomService.getCinemaRoomPageCount(size)).thenReturn(ResponseEntity.ok(responseObject));

        // Act & Assert
        mockMvc.perform(get("/api/cinema-room/page-count")
                .param("size", String.valueOf(size))
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Total pages for cinema rooms"))
                .andExpect(jsonPath("$.data").value(3));
    }

    @Test
    void testUpdateCinemaRoom() throws Exception {
        // Arrange
        Long roomId = 1L;
        CinemaRoomRequest request = new CinemaRoomRequest();
        request.setRoomName("Updated Room");
        request.setScreenType("IMAX");
        request.setSeatHang("12");
        request.setSeatCot("12");

        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Cinema room updated successfully",
 null);
        when(cinemaRoomService.updateCinemaRoom(eq(roomId),
 any(CinemaRoomRequest.class))).thenReturn(ResponseEntity.ok(responseObject));

        // Act & Assert
        mockMvc.perform(put("/api/cinema-room/{id}", roomId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Cinema room updated successfully"));
    }

    @Test
    void testDeleteCinemaRoom() throws Exception {
        // Arrange
        Long roomId = 1L;
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Cinema room deleted successfully",
 null);
        when(cinemaRoomService.deleteCinemaRoom(roomId)).thenReturn(ResponseEntity.ok(responseObject));

        // Act & Assert
        mockMvc.perform(patch("/api/cinema-room/{id}", roomId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Cinema room deleted successfully"));
    }
 }
