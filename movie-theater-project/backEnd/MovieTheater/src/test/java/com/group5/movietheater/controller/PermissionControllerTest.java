 package com.group5.movietheater.controller;

 import com.fasterxml.jackson.databind.ObjectMapper;
 import com.group5.movietheater.dto.request.PermissionRequest;
 import com.group5.movietheater.dto.response.PermissionResponse;
 import com.group5.movietheater.dto.response.ResponseObject;
 import com.group5.movietheater.service.PermissionService;
 import org.junit.jupiter.api.BeforeEach;
 import org.junit.jupiter.api.Test;
 import org.mockito.InjectMocks;
 import org.mockito.Mock;
 import org.mockito.MockitoAnnotations;
 import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
 import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
 import org.springframework.data.domain.Page;
 import org.springframework.data.domain.PageImpl;
 import org.springframework.data.domain.PageRequest;
 import org.springframework.data.domain.Pageable;
 import org.springframework.http.HttpStatus;
 import org.springframework.http.MediaType;
 import org.springframework.security.test.context.support.WithMockUser;
 import org.springframework.test.web.servlet.MockMvc;
 import org.springframework.test.web.servlet.MvcResult;
 import org.springframework.test.web.servlet.setup.MockMvcBuilders;

 import java.util.ArrayList;
 import java.util.Arrays;
 import java.util.Collections;
 import java.util.List;

 import static org.junit.jupiter.api.Assertions.assertEquals;
 import static org.mockito.ArgumentMatchers.*;
 import static org.mockito.Mockito.*;
 import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
 import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// @WebMvcTest(PermissionController.class)
// @AutoConfigureMockMvc(addFilters = false)
 public class PermissionControllerTest {

    private MockMvc mockMvc;

    @Mock
    private PermissionService permissionService;

    @Mock
    private PermissionResponse permissionResponse;

    @InjectMocks
    private PermissionController permissionController;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(permissionController).build();
    }

    @Test
    void testCreatePermission_Success() throws Exception {
        // Arrange
        PermissionRequest request = PermissionRequest.builder()
                .name("TEST_PERMISSION")
                .description("Test permission description")
                .build();

        PermissionResponse response = PermissionResponse.builder()
                .name("TEST_PERMISSION")
                .description("Test permission description")
                .build();

        when(permissionService.createPermission(any(PermissionRequest.class))).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/api/permissions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.CREATED.value()))
                .andExpect(jsonPath("$.message").value("Permission created successfully"))
                .andExpect(jsonPath("$.data.name").value("TEST_PERMISSION"))
                .andExpect(jsonPath("$.data.description").value("Test permission description"));

        verify(permissionService, times(1)).createPermission(any(PermissionRequest.class));
    }



    @Test
    void testGetAllPermissions_Success() throws Exception {
        List<PermissionResponse> permissionList = Arrays.asList(
                PermissionResponse.builder().name("PERMISSION_1").description("desc 1").build(),
                PermissionResponse.builder().name("PERMISSION_2").description("desc 2").build()
        );

        Page<PermissionResponse> permissionPage = new PageImpl<>(permissionList, PageRequest.of(0, 10), permissionList.size());

        when(permissionService.getAllPermissions(any())).thenReturn(permissionPage);

        mockMvc.perform(get("/api/permissions").param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Permissions retrieved successfully"))
                .andExpect(jsonPath("$.data.content[0].name").value("PERMISSION_1"))
                .andExpect(jsonPath("$.data.content[1].name").value("PERMISSION_2"));

        verify(permissionService, times(1)).getAllPermissions(any());
    }

    @Test
    void testGetPermissionByName_Success() throws Exception {
        // Arrange
        String permissionName = "TEST_PERMISSION";

        PermissionResponse response = PermissionResponse.builder()
                .name("TEST_PERMISSION")
                .description("Test permission description")
                .build();

        when(permissionService.getPermissionByName(anyString())).thenReturn(response);

        // Act & Assert
        mockMvc.perform(get("/api/permissions/{name}", permissionName))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Permission retrieved successfully"))
                .andExpect(jsonPath("$.data.name").value("TEST_PERMISSION"))
                .andExpect(jsonPath("$.data.description").value("Test permission description"));

        verify(permissionService, times(1)).getPermissionByName(permissionName);
    }

    @Test
    void testCreatePermission_ValidationFailure() throws Exception {
        // Arrange
        PermissionRequest request = PermissionRequest.builder()
                // Missing required fields
                .build();

        // Act & Assert
        mockMvc.perform(post("/api/permissions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(permissionService, never()).createPermission(any(PermissionRequest.class));
    }

    @Test
    void testUpdatePermission_ValidationFailure() throws Exception {
        // Arrange
        String permissionName = "EXISTING_PERMISSION";
        PermissionRequest request = PermissionRequest.builder()
                // Missing required fields
                .build();

        // Act & Assert
        mockMvc.perform(put("/api/permissions/{name}", permissionName)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(permissionService, never()).updatePermission(anyString(), any(PermissionRequest.class));
    }
 }
