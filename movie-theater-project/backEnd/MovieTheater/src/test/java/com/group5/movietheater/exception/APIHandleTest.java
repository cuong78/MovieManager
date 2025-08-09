 package com.group5.movietheater.exception;

 import com.group5.movietheater.dto.response.ResponseObject;
 import com.group5.movietheater.exception.exceptions.*;
 import com.group5.movietheater.exception.exceptions.IllegalArgumentException;
 import jakarta.validation.ConstraintViolation;
 import jakarta.validation.ConstraintViolationException;
 import org.junit.jupiter.api.BeforeEach;
 import org.junit.jupiter.api.Test;
 import org.mockito.InjectMocks;
 import org.mockito.MockitoAnnotations;
 import org.springframework.http.HttpStatus;
 import org.springframework.http.ResponseEntity;
 import org.springframework.validation.BindingResult;
 import org.springframework.validation.FieldError;
 import org.springframework.web.bind.MethodArgumentNotValidException;

 import jakarta.validation.Path;
 import java.sql.SQLIntegrityConstraintViolationException;
 import java.util.HashSet;
 import java.util.List;
 import java.util.Set;

 import static org.junit.jupiter.api.Assertions.*;
 import static org.mockito.Mockito.mock;
 import static org.mockito.Mockito.when;

 public class APIHandleTest {
    @InjectMocks
    private APIHandle apiHandle;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testHandleValidationExceptions() {
        // Arrange
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError1 = new FieldError("object", "field1", "error message 1");
        FieldError fieldError2 = new FieldError("object", "field2", "error message 2");

        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError1, fieldError2));

        // Act
        ResponseEntity<ResponseObject> response = apiHandle.handleValidationExceptions(ex);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatusCode());
        assertEquals("field1: error message 1, field2: error message 2", response.getBody().getMessage());
        assertNull(response.getBody().getData());
    }

    @Test
    void testHandleConstraintViolation() {
        // Arrange
        ConstraintViolationException ex = mock(ConstraintViolationException.class);
        Set<ConstraintViolation<?>> violations = new HashSet<>();

        ConstraintViolation<?> violation1 = mock(ConstraintViolation.class);
        Path path1 = mock(Path.class);
        when(path1.toString()).thenReturn("field1");
        when(violation1.getPropertyPath()).thenReturn(path1);
        when(violation1.getMessage()).thenReturn("error message 1");

        ConstraintViolation<?> violation2 = mock(ConstraintViolation.class);
        Path path2 = mock(Path.class);
        when(path2.toString()).thenReturn("field2");
        when(violation2.getPropertyPath()).thenReturn(path2);
        when(violation2.getMessage()).thenReturn("error message 2");

        violations.add(violation1);
        violations.add(violation2);

        when(ex.getConstraintViolations()).thenReturn(violations);

        // Act
        ResponseEntity<ResponseObject> response = apiHandle.handleConstraintViolation(ex);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatusCode());
        // Since Set doesn't guarantee order, we need to check that both field errors are in the message
        String message = response.getBody().getMessage();
        assertTrue(message.contains("field1: error message 1") && message.contains("field2: error message 2"));
        assertNull(response.getBody().getData());
    }

    @Test
    void testHandleDuplicate() {
        // Arrange
        SQLIntegrityConstraintViolationException ex = new SQLIntegrityConstraintViolationException("Duplicate entry");

        // Act
        ResponseEntity<ResponseObject> response = apiHandle.handleDuplicate(ex);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatusCode());
        assertEquals("Duplicate entry", response.getBody().getMessage());
        assertNull(response.getBody().getData());
    }

    @Test
    void testHandleNullPointer() {
        // Arrange
        NullPointerException ex = new NullPointerException("Null pointer error");

        // Act
        ResponseEntity<ResponseObject> response = apiHandle.handleNullPointer(ex);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatusCode());
        assertEquals("Null pointer error", response.getBody().getMessage());
        assertNull(response.getBody().getData());
    }

    @Test
    void testHandleUnauthorizedException() {
        // Arrange
        UnauthorizedException ex = new UnauthorizedException("Unauthorized access");

        // Act
        ResponseEntity<ResponseObject> response = apiHandle.handleUnauthorizedException(ex);

        // Assert
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals(HttpStatus.UNAUTHORIZED.value(), response.getBody().getStatusCode());
        assertEquals("Unauthorized access", response.getBody().getMessage());
        assertNull(response.getBody().getData());
    }

    @Test
    void testHandleRuntimeExceptionException() {
        // Arrange
        RuntimeException ex = new RuntimeException("Runtime error");

        // Act
        ResponseEntity<ResponseObject> response = apiHandle.handleRuntimeExceptionException(ex);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatusCode());
        assertEquals("Runtime error", response.getBody().getMessage());
        assertNull(response.getBody().getData());
    }

    @Test
    void testHandleNotFoundException() {
        // Arrange
        NotFoundException ex = new NotFoundException("Resource not found");

        // Act
        ResponseEntity<ResponseObject> response = apiHandle.handleNotFoundException(ex);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND.value(), response.getBody().getStatusCode());
        assertEquals("Resource not found", response.getBody().getMessage());
        assertNull(response.getBody().getData());
    }

    @Test
    void testHandleConflictException() {
        // Arrange
        ConflictException ex = new ConflictException("Conflict error");

        // Act
        ResponseEntity<ResponseObject> response = apiHandle.handleConflictException(ex);

        // Assert
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(HttpStatus.CONFLICT.value(), response.getBody().getStatusCode());
        assertEquals("Conflict error", response.getBody().getMessage());
        assertNull(response.getBody().getData());
    }

    @Test
    void testHandleBadRequestException() {
        // Arrange
        BadRequestException ex = new BadRequestException("Bad request error");

        // Act
        ResponseEntity<ResponseObject> response = apiHandle.handleBadRequestException(ex);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatusCode());
        assertEquals("Bad request error", response.getBody().getMessage());
        assertNull(response.getBody().getData());
    }

    @Test
    void testHandleForbiddenException() {
        // Arrange
        ForbiddenException ex = new ForbiddenException("Forbidden error");

        // Act
        ResponseEntity<ResponseObject> response = apiHandle.handleForbiddenException(ex);

        // Assert
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN.value(), response.getBody().getStatusCode());
        assertEquals("Forbidden error", response.getBody().getMessage());
        assertNull(response.getBody().getData());
    }

    @Test
    void testHandleTokenRefreshException() {
        // Arrange
        TokenRefreshException ex = new TokenRefreshException("refresh_token", "Token is expired");

        // Act
        ResponseEntity<ResponseObject> response = apiHandle.handleTokenRefreshException(ex);

        // Assert
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN.value(), response.getBody().getStatusCode());
        assertEquals("Failed for [refresh_token]: Token is expired", response.getBody().getMessage());
        assertNull(response.getBody().getData());
    }

    @Test
    void testHandleInternalServerErrorException() {
        // Arrange
        InternalServerErrorException ex = new InternalServerErrorException("Internal server error occurred");

        // Act
        ResponseEntity<ResponseObject> response = apiHandle.handleTokenRefreshException(ex);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.getBody().getStatusCode());
        assertEquals("Internal server error occurred", response.getBody().getMessage());
        assertNull(response.getBody().getData());
    }

    @Test
    void testHandleResourceNotFoundException() {
        // Arrange
        ResourceNotFoundException ex = new ResourceNotFoundException("Resource not found");

        // Act
        ResponseEntity<ResponseObject> response = apiHandle.handleResourceNotFoundException(ex);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND.value(), response.getBody().getStatusCode());
        assertEquals("Resource not found", response.getBody().getMessage());
        assertNull(response.getBody().getData());
    }

    @Test
    void testHandleIllegalArgumentException() {
        // Arrange
        IllegalArgumentException ex = new IllegalArgumentException("Illegal argument provided");

        // Act
        ResponseEntity<ResponseObject> response = apiHandle.handleIllegalArgumentException(ex);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatusCode());
        assertEquals("Illegal argument provided", response.getBody().getMessage());
        assertNull(response.getBody().getData());
    }
 }
