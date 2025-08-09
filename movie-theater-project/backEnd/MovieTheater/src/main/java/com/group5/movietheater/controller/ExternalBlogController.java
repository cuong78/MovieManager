package com.group5.movietheater.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.service.ExternalBlogService;

@RestController
@RequestMapping("/api/movie-blogs")
@CrossOrigin(origins = "*")
public class ExternalBlogController {
    @Autowired
    private ExternalBlogService externalBlogService;

    @GetMapping("/now-showing")
    public ResponseEntity<ResponseObject> getNowShowingMovies(
            @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size) {

        String query = "(now showing OR in theaters) AND (movie OR film)";
        return ResponseEntity.ok(externalBlogService.fetchMovieBlogs(query, page, size));
    }

    @GetMapping("/coming-soon")
    public ResponseEntity<ResponseObject> getComingSoonMovies(
            @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size) {

        String query = "(coming soon OR upcoming) AND (movie OR film)";
        return ResponseEntity.ok(externalBlogService.fetchMovieBlogs(query, page, size));
    }

    @GetMapping("/reviews")
    public ResponseEntity<ResponseObject> getMovieReviews(
            @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size) {

        String query = "(movie review OR film criticism)";
        return ResponseEntity.ok(externalBlogService.fetchMovieBlogs(query, page, size));
    }
}
