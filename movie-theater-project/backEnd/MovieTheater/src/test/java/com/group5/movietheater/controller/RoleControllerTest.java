 package com.group5.movietheater.controller;

 import com.fasterxml.jackson.databind.ObjectMapper;
 import com.group5.movietheater.dto.request.PermissionsRequest;
 import com.group5.movietheater.dto.request.RoleRequest;
 import com.group5.movietheater.dto.response.ResponseObject;
 import com.group5.movietheater.dto.response.RoleResponse;
 import com.group5.movietheater.service.RoleService;
 import org.junit.jupiter.api.BeforeEach;
 import org.junit.jupiter.api.Test;
 import org.mockito.InjectMocks;
 import org.mockito.Mock;
 import org.mockito.MockitoAnnotations;
 import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
 import org.springframework.data.domain.Page;
 import org.springframework.data.domain.PageImpl;
 import org.springframework.data.domain.PageRequest;
 import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
 import org.springframework.http.HttpStatus;
 import org.springframework.http.MediaType;
 import org.springframework.security.test.context.support.WithMockUser;
 import org.springframework.test.web.servlet.MockMvc;
 import org.springframework.test.web.servlet.setup.MockMvcBuilders;

 import java.time.LocalDateTime;
 import java.util.ArrayList;
 import java.util.HashSet;
 import java.util.List;
 import java.util.Set;

 import static org.mockito.ArgumentMatchers.*;
 import static org.mockito.Mockito.*;
 import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
 import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
 import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


 public class RoleControllerTest {

    private MockMvc mockMvc;

    @Mock
    private RoleService roleService;

    @InjectMocks
    private RoleController roleController;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(roleController).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()).build();

        // Configure ObjectMapper for LocalDateTime serialization
        objectMapper.findAndRegisterModules();
    }

    @Test
    void testCreateRole_Success() throws Exception {
        // Arrange
        Set<String> permissions = new HashSet<>();
        permissions.add("READ_USERS");
        permissions.add("WRITE_USERS");

        RoleRequest request = new RoleRequest();
        request.setName("TEST_ROLE");
        request.setDescription("Test role description");
        request.setPermissionNames(permissions);

        RoleResponse response = RoleResponse.builder()
                .name("TEST_ROLE")
                .description("Test role description")
                .permissions(permissions)
                .createdAt(LocalDateTime.now())
                .build();

        when(roleService.createRole(any(RoleRequest.class))).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/api/roles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.CREATED.value()))
                .andExpect(jsonPath("$.message").value("Role created successfully"))
                .andExpect(jsonPath("$.data.name").value("TEST_ROLE"))
                .andExpect(jsonPath("$.data.description").value("Test role description"));

        verify(roleService, times(1)).createRole(any(RoleRequest.class));
    }

    @Test
    void testUpdateRole_Success() throws Exception {
        // Arrange
        String roleName = "EXISTING_ROLE";

        Set<String> permissions = new HashSet<>();
        permissions.add("READ_USERS");
        permissions.add("WRITE_USERS");
        permissions.add("DELETE_USERS");

        RoleRequest request = new RoleRequest();
        request.setName("UPDATED_ROLE");
        request.setDescription("Updated role description");
        request.setPermissionNames(permissions);

        RoleResponse response = RoleResponse.builder()
                .name("UPDATED_ROLE")
                .description("Updated role description")
                .permissions(permissions)
                .updatedAt(LocalDateTime.now())
                .build();

        when(roleService.updateRole(anyString(), any(RoleRequest.class))).thenReturn(response);

        // Act & Assert
        mockMvc.perform(put("/api/roles/{name}", roleName)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Role updated successfully"))
                .andExpect(jsonPath("$.data.name").value("UPDATED_ROLE"))
                .andExpect(jsonPath("$.data.description").value("Updated role description"));

        verify(roleService, times(1)).updateRole(eq(roleName), any(RoleRequest.class));
    }

     @Test
     @WithMockUser(authorities = {"ROLE_MANAGE"})
     void testGetAllRoles_Success() throws Exception {
         // Prepare roles list with full fields, avoiding nulls if possible
         List<RoleResponse> roles = List.of(
                 RoleResponse.builder()
                         .name("ROLE_1")
                         .description("desc 1")
                         .permissions(Set.of("READ_USERS"))
                         .createdAt(LocalDateTime.now())
                         .build(),
                 RoleResponse.builder()
                         .name("ROLE_2")
                         .description("desc 2")
                         .permissions(Set.of("WRITE_USERS"))
                         .createdAt(LocalDateTime.now())
                         .build()
         );

         Page<RoleResponse> page = new PageImpl<>(roles, PageRequest.of(0, 10), roles.size());

         when(roleService.getAllRoles(any(PageRequest.class))).thenReturn(page);

         mockMvc.perform(get("/api/roles")
                         .param("page", "0")
                         .param("size", "10"))
                 .andExpect(status().isOk())
                 .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                 .andExpect(jsonPath("$.message").value("Roles retrieved successfully"))
                 .andExpect(jsonPath("$.data.content[0].name").value("ROLE_1"))
                 .andExpect(jsonPath("$.data.content[1].name").value("ROLE_2"));

         verify(roleService, times(1)).getAllRoles(any(PageRequest.class));
     }

     @Test
    void testGetRoleByName_Success() throws Exception {
        // Arrange
        String roleName = "TEST_ROLE";

        Set<String> permissions = new HashSet<>();
        permissions.add("READ_USERS");
        permissions.add("WRITE_USERS");

        RoleResponse response = RoleResponse.builder()
                .name("TEST_ROLE")
                .description("Test role description")
                .permissions(permissions)
                .build();

        when(roleService.getRoleByName(anyString())).thenReturn(response);

        // Act & Assert
        mockMvc.perform(get("/api/roles/{name}", roleName))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Role retrieved successfully"))
                .andExpect(jsonPath("$.data.name").value("TEST_ROLE"))
                .andExpect(jsonPath("$.data.description").value("Test role description"));

        verify(roleService, times(1)).getRoleByName(roleName);
    }

    @Test
    void testDeleteRole_Success() throws Exception {
        // Arrange
        String roleName = "TEST_ROLE";

        doNothing().when(roleService).deleteRole(anyString());

        // Act & Assert
        mockMvc.perform(delete("/api/roles/{name}", roleName))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Role deleted successfully"));

        verify(roleService, times(1)).deleteRole(roleName);
    }

    @Test
    void testAssignRoleToUser_Success() throws Exception {
        // Arrange
        Long userId = 1L;
        String roleName = "TEST_ROLE";

        doNothing().when(roleService).assignRoleToUser(anyLong(), anyString());

        // Act & Assert
        mockMvc.perform(post("/api/roles/assign")
                .param("userId", userId.toString())
                .param("roleName", roleName))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Role assigned successfully"));

        verify(roleService, times(1)).assignRoleToUser(userId, roleName);
    }

    @Test
    void testRemoveRoleFromUser_Success() throws Exception {
        // Arrange
        Long userId = 1L;
        String roleName = "TEST_ROLE";

        doNothing().when(roleService).removeRoleFromUser(anyLong(), anyString());

        // Act & Assert
        mockMvc.perform(post("/api/roles/remove")
                .param("userId", userId.toString())
                .param("roleName", roleName))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Role removed successfully"));

        verify(roleService, times(1)).removeRoleFromUser(userId, roleName);
    }

    @Test
    void testAddPermissionsToRole_Success() throws Exception {
        // Arrange
        String roleName = "TEST_ROLE";

        Set<String> permissions = new HashSet<>();
        permissions.add("READ_USERS");
        permissions.add("WRITE_USERS");

        PermissionsRequest request = new PermissionsRequest();
        request.setPermissionNames(permissions);

        RoleResponse response = RoleResponse.builder()
                .name("TEST_ROLE")
                .description("Test role description")
                .permissions(permissions)
                .build();

        when(roleService.addPermissionsToRole(anyString(), any(PermissionsRequest.class))).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/api/roles/{name}/permissions", roleName)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Permissions added to role successfully"))
                .andExpect(jsonPath("$.data.name").value("TEST_ROLE"));

        verify(roleService, times(1)).addPermissionsToRole(eq(roleName), any(PermissionsRequest.class));
    }

    @Test
    void testRemovePermissionsFromRole_Success() throws Exception {
        // Arrange
        String roleName = "TEST_ROLE";

        Set<String> permissions = new HashSet<>();
        permissions.add("READ_USERS");

        PermissionsRequest request = new PermissionsRequest();
        request.setPermissionNames(permissions);

        Set<String> remainingPermissions = new HashSet<>();
        remainingPermissions.add("WRITE_USERS");

        RoleResponse response = RoleResponse.builder()
                .name("TEST_ROLE")
                .description("Test role description")
                .permissions(remainingPermissions)
                .build();

        when(roleService.removePermissionsFromRole(anyString(), any(PermissionsRequest.class))).thenReturn(response);

        // Act & Assert
        mockMvc.perform(delete("/api/roles/{name}/permissions", roleName)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Permissions removed from role successfully"))
                .andExpect(jsonPath("$.data.name").value("TEST_ROLE"));

        verify(roleService, times(1)).removePermissionsFromRole(eq(roleName), any(PermissionsRequest.class));
    }

    @Test
    void testCreateRole_ValidationFailure() throws Exception {
        // Arrange
        RoleRequest request = new RoleRequest();
        // Missing required fields

        // Act & Assert
        mockMvc.perform(post("/api/roles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(roleService, never()).createRole(any(RoleRequest.class));
    }

    @Test
    void testUpdateRole_ValidationFailure() throws Exception {
        // Arrange
        String roleName = "EXISTING_ROLE";
        RoleRequest request = new RoleRequest();
        // Missing required fields

        // Act & Assert
        mockMvc.perform(put("/api/roles/{name}", roleName)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(roleService, never()).updateRole(anyString(), any(RoleRequest.class));
    }
 }
