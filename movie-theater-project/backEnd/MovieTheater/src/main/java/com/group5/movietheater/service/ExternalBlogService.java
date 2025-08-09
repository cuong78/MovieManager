package com.group5.movietheater.service;

import com.group5.movietheater.dto.response.ResponseObject;

public interface ExternalBlogService {
    ResponseObject fetchMovieBlogs(String query, int page, int size);

}
