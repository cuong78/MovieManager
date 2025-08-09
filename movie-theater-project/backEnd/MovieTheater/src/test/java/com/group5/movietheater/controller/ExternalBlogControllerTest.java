package com.group5.movietheater.controller;

import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.service.ExternalBlogService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExternalBlogControllerTest {

    @Mock
    private ExternalBlogService externalBlogService;

    @InjectMocks
    private ExternalBlogController controller;

    private final ResponseObject mockResponse = new ResponseObject(); // Giả định ResponseObject có constructor mặc định

    @Test
    void getNowShowingMovies_defaultParams() {
        // 1. Thiết lập mock
        when(externalBlogService.fetchMovieBlogs("(now showing OR in theaters) AND (movie OR film)", 1, 10))
                .thenReturn(mockResponse);

        // 2. Gọi phương thức controller
        ResponseEntity<ResponseObject> response = controller.getNowShowingMovies(1, 10);

        // 3. Kiểm tra kết quả
        assertAll(
                () -> assertEquals(HttpStatus.OK, response.getStatusCode()),
                () -> assertEquals(mockResponse, response.getBody()),
                () -> verify(externalBlogService, times(1))
                        .fetchMovieBlogs("(now showing OR in theaters) AND (movie OR film)", 1, 10)
        );
    }

    @Test
    void getNowShowingMovies_customParams() {
        // Kiểm tra với tham số tùy chỉnh
        when(externalBlogService.fetchMovieBlogs(anyString(), eq(2), eq(20)))
                .thenReturn(mockResponse);

        ResponseEntity<ResponseObject> response = controller.getNowShowingMovies(2, 20);

        assertAll(
                () -> assertEquals(HttpStatus.OK, response.getStatusCode()),
                () -> assertEquals(mockResponse, response.getBody()),
                () -> verify(externalBlogService, times(1))
                        .fetchMovieBlogs("(now showing OR in theaters) AND (movie OR film)", 2, 20)
        );
    }

    @Test
    void getComingSoonMovies_defaultParams() {
        when(externalBlogService.fetchMovieBlogs("(coming soon OR upcoming) AND (movie OR film)", 1, 10))
                .thenReturn(mockResponse);

        ResponseEntity<ResponseObject> response = controller.getComingSoonMovies(1, 10);

        assertAll(
                () -> assertEquals(HttpStatus.OK, response.getStatusCode()),
                () -> assertEquals(mockResponse, response.getBody()),
                () -> verify(externalBlogService, times(1))
                        .fetchMovieBlogs("(coming soon OR upcoming) AND (movie OR film)", 1, 10)
        );
    }

    @Test
    void getComingSoonMovies_customParams() {
        when(externalBlogService.fetchMovieBlogs(anyString(), eq(3), eq(15)))
                .thenReturn(mockResponse);

        ResponseEntity<ResponseObject> response = controller.getComingSoonMovies(3, 15);

        assertAll(
                () -> assertEquals(HttpStatus.OK, response.getStatusCode()),
                () -> assertEquals(mockResponse, response.getBody()),
                () -> verify(externalBlogService, times(1))
                        .fetchMovieBlogs("(coming soon OR upcoming) AND (movie OR film)", 3, 15)
        );
    }

    @Test
    void getMovieReviews_defaultParams() {
        when(externalBlogService.fetchMovieBlogs("(movie review OR film criticism)", 1, 10))
                .thenReturn(mockResponse);

        ResponseEntity<ResponseObject> response = controller.getMovieReviews(1, 10);

        assertAll(
                () -> assertEquals(HttpStatus.OK, response.getStatusCode()),
                () -> assertEquals(mockResponse, response.getBody()),
                () -> verify(externalBlogService, times(1))
                        .fetchMovieBlogs("(movie review OR film criticism)", 1, 10)
        );
    }

    @Test
    void getMovieReviews_customParams() {
        when(externalBlogService.fetchMovieBlogs(anyString(), eq(5), eq(25)))
                .thenReturn(mockResponse);

        ResponseEntity<ResponseObject> response = controller.getMovieReviews(5, 25);

        assertAll(
                () -> assertEquals(HttpStatus.OK, response.getStatusCode()),
                () -> assertEquals(mockResponse, response.getBody()),
                () -> verify(externalBlogService, times(1))
                        .fetchMovieBlogs("(movie review OR film criticism)", 5, 25)
        );
    }
}
