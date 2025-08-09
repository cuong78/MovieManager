package com.group5.movietheater.service;

import org.springframework.data.domain.Page;

import com.group5.movietheater.dto.request.FeedbackFilterRequest;
import com.group5.movietheater.dto.request.FeedbackRequest;
import com.group5.movietheater.dto.response.FeedbackResponse;
import com.group5.movietheater.dto.response.MovieFeedbackSummaryResponse;

public interface FeedbackService {
    FeedbackResponse createFeedback(Long userId, String bookingId, FeedbackRequest request);

    Page<FeedbackResponse> getFeedbacksByMovie(Long movieId, Integer rating, int page, int size);

    Page<FeedbackResponse> filterFeedbacksByMovie(
            Long movieId, FeedbackFilterRequest request, int page, int size, boolean isAdmin);

    FeedbackResponse replyToFeedback(Long feedbackId, String reply);

    void hideFeedback(Long feedbackId);

    void deleteFeedback(Long feedbackId);

    void unhideFeedback(Long feedbackId);

    Page<FeedbackResponse> getFeedbacksByUser(Long userId, int page, int size);

    Page<FeedbackResponse> getFeedbacksByUsername(String username, int page, int size);

    Page<MovieFeedbackSummaryResponse> getMovieFeedbackSummaries(String keyword, int page, int size);

    void deleteAdminReply(Long feedbackId);
}
