package com.group5.movietheater.serviceimpl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.group5.movietheater.entity.Booking;
import com.group5.movietheater.entity.Feedback;
import com.group5.movietheater.entity.Movie;
import com.group5.movietheater.entity.User;
import com.group5.movietheater.repository.BookingRepository;
import com.group5.movietheater.repository.FeedbackRepository;
import com.group5.movietheater.repository.UserRepository;
import jakarta.transaction.Transactional;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.group5.movietheater.dto.request.FeedbackFilterRequest;
import com.group5.movietheater.dto.request.FeedbackRequest;
import com.group5.movietheater.dto.response.FeedbackResponse;
import com.group5.movietheater.dto.response.MovieFeedbackSummaryResponse;

import com.group5.movietheater.enums.BookingStatus;
import com.group5.movietheater.exception.exceptions.NotFoundException;
import com.group5.movietheater.mapper.FeedbackMapper;

import com.group5.movietheater.service.FeedbackService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FeedbackServiceImpl implements FeedbackService {

    // Constants to avoid duplicate literals
    private static final String CREATED_AT_FIELD = "createdAt";
    private static final String FEEDBACK_NOT_EXISTS_MESSAGE = "Phản hồi không tồn tại";
    private static final String USER_NOT_EXISTS_MESSAGE = "User không tồn tại";
    private static final String BOOKING_NOT_EXISTS_MESSAGE = "Booking không tồn tại";
    private static final String RATING_INVALID_MESSAGE = "Rating phải là số nguyên từ 1 đến 5";

    // Rating validation constants
    private static final int MIN_RATING = 1;
    private static final int MAX_RATING = 5;

    // Date constants for default filtering
    private static final int DEFAULT_YEAR = 1970;
    private static final int DEFAULT_MONTH = 1;
    private static final int DEFAULT_DAY = 1;
    private static final int END_OF_DAY_HOUR = 23;
    private static final int END_OF_DAY_MINUTE = 59;

    private final FeedbackRepository feedbackRepository;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final FeedbackMapper feedbackMapper = FeedbackMapper.INSTANCE;

    @Override
    public FeedbackResponse createFeedback(Long userId, String bookingId, FeedbackRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException(USER_NOT_EXISTS_MESSAGE));

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new NotFoundException(BOOKING_NOT_EXISTS_MESSAGE));

        if (!booking.getUser().getUserId().equals(userId)) {
            throw new IllegalArgumentException("Booking không thuộc về user này");
        }

        Movie movie = bookingRepository
                .findMovieByBookingId(bookingId)
                .orElseThrow(() -> new IllegalStateException("Booking không liên kết với phim hợp lệ"));

        if (feedbackRepository.existsByBookingBookingId(bookingId)) {
            throw new IllegalArgumentException("Bạn đã gửi phản hồi cho booking này rồi");
        }

        Feedback feedback = feedbackMapper.feedbackRequestToFeedback(request);
        feedback.setUser(user);
        feedback.setMovie(movie);
        feedback.setBooking(booking);
        feedback.setCreatedAt(LocalDateTime.now());
        feedback.setHidden(false);

        feedback = feedbackRepository.save(feedback);

        booking.setStatus(BookingStatus.FULFILLED);
        bookingRepository.save(booking);

        return feedbackMapper.feedbackToFeedbackResponse(feedback);
    }

    @Override
    public Page<FeedbackResponse> getFeedbacksByMovie(Long movieId, Integer rating, int page, int size) {
        // Fix: Use constant for field name
        Pageable pageable = PageRequest.of(page, size, Sort.by(CREATED_AT_FIELD).descending());

        Page<Feedback> feedbackPage;

        if (isValidRating(rating)) {
            feedbackPage = feedbackRepository.findByMovie_MovieIdAndRatingAndHiddenFalse(movieId, rating, pageable);
        } else {
            feedbackPage = feedbackRepository.findByMovie_MovieIdAndHiddenFalse(movieId, pageable);
        }

        return feedbackPage.map(feedbackMapper::feedbackToFeedbackResponse);
    }

    @Override
    public Page<FeedbackResponse> filterFeedbacksByMovie(
            Long movieId, FeedbackFilterRequest request, int page, int size, boolean isAdmin) {
        // Fix: Use constant for field name
        Pageable pageable = PageRequest.of(page, size, Sort.by(CREATED_AT_FIELD).descending());

        Integer rating = parseRating(request.getRating());

        LocalDateTime from = (request.getFromDate() != null)
                ? request.getFromDate().atStartOfDay()
                : LocalDate.of(DEFAULT_YEAR, DEFAULT_MONTH, DEFAULT_DAY).atStartOfDay();
        LocalDateTime to = (request.getToDate() != null)
                ? request.getToDate().atTime(END_OF_DAY_HOUR, END_OF_DAY_MINUTE)
                : LocalDate.now().plusDays(1).atStartOfDay();

        Page<Feedback> pageResult = fetchFeedbacks(movieId, rating, from, to, pageable, isAdmin);
        return pageResult.map(feedbackMapper::feedbackToFeedbackResponse);
    }

    /**
     * Parse rating from string with proper error handling
     * Fixes: PreserveStackTrace
     */
    private Integer parseRating(String ratingStr) {
        if (!StringUtils.hasText(ratingStr)) {
            return null;
        }

        try {
            return Integer.parseInt(ratingStr);
        } catch (NumberFormatException e) {
            // Fix: Preserve stack trace
            throw new IllegalArgumentException(RATING_INVALID_MESSAGE, e);
        }
    }

    /**
     * Check if rating is valid
     */
    private boolean isValidRating(Integer rating) {
        return rating != null && rating >= MIN_RATING && rating <= MAX_RATING;
    }

    private Page<Feedback> fetchFeedbacks(
            Long movieId, Integer rating, LocalDateTime from, LocalDateTime to, Pageable pageable, boolean isAdmin) {
        if (rating != null) {
            return isAdmin
                    ? feedbackRepository.findByMovie_MovieIdAndRatingAndCreatedAtBetween(
                    movieId, rating, from, to, pageable)
                    : feedbackRepository.findByMovie_MovieIdAndRatingAndCreatedAtBetweenAndHiddenFalse(
                    movieId, rating, from, to, pageable);
        }
        return isAdmin
                ? feedbackRepository.findByMovie_MovieIdAndCreatedAtBetween(movieId, from, to, pageable)
                : feedbackRepository.findByMovie_MovieIdAndCreatedAtBetweenAndHiddenFalse(movieId, from, to, pageable);
    }

    @Override
    public FeedbackResponse replyToFeedback(Long feedbackId, String reply) {
        // Fix: Use constant for error message
        Feedback feedback = feedbackRepository
                .findById(feedbackId)
                .orElseThrow(() -> new NotFoundException(FEEDBACK_NOT_EXISTS_MESSAGE));

        feedback.setAdminReply(reply);
        feedback = feedbackRepository.save(feedback);
        return feedbackMapper.feedbackToFeedbackResponse(feedback);
    }

    @Override
    public void hideFeedback(Long feedbackId) {
        // Fix: Use constant for error message
        Feedback feedback = feedbackRepository
                .findById(feedbackId)
                .orElseThrow(() -> new NotFoundException(FEEDBACK_NOT_EXISTS_MESSAGE));

        feedback.setHidden(true);
        feedbackRepository.save(feedback);
    }

    @Override
    public void deleteFeedback(Long feedbackId) {
        if (!feedbackRepository.existsById(feedbackId)) {
            // Fix: Use constant for error message
            throw new NotFoundException(FEEDBACK_NOT_EXISTS_MESSAGE);
        }
        feedbackRepository.deleteById(feedbackId);
    }

    @Override
    public void unhideFeedback(Long feedbackId) {
        // Fix: Use constant for error message
        Feedback feedback = feedbackRepository
                .findById(feedbackId)
                .orElseThrow(() -> new NotFoundException(FEEDBACK_NOT_EXISTS_MESSAGE));

        feedback.setHidden(false);
        feedbackRepository.save(feedback);
    }

    @Override
    public Page<FeedbackResponse> getFeedbacksByUser(Long userId, int page, int size) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException(USER_NOT_EXISTS_MESSAGE));

        // Fix: Use constant for field name
        Pageable pageable = PageRequest.of(page, size, Sort.by(CREATED_AT_FIELD).descending());
        Page<Feedback> feedbackPage = feedbackRepository.findByUser(user, pageable);

        return feedbackPage.map(feedbackMapper::feedbackToFeedbackResponse);
    }

    @Override
    public Page<FeedbackResponse> getFeedbacksByUsername(String username, int page, int size) {
        User user = userRepository
                .findByUsername(username)
                .orElseThrow(() -> new NotFoundException("Người dùng không tồn tại"));

        // Fix: Use constant for field name
        Pageable pageable = PageRequest.of(page, size, Sort.by(CREATED_AT_FIELD).descending());
        Page<Feedback> feedbackPage = feedbackRepository.findByUser(user, pageable);

        return feedbackPage.map(feedbackMapper::feedbackToFeedbackResponse);
    }

    @SuppressWarnings("PMD.InefficientEmptyStringCheck")
    @Override
    public Page<MovieFeedbackSummaryResponse> getMovieFeedbackSummaries(String keyword, int page, int size) {
        List<MovieFeedbackSummaryResponse> fullList;
        
        if (keyword == null || keyword.trim().isEmpty()) {
            fullList = feedbackRepository.findAllMovieFeedbackSummaries();
        } else {
            fullList = feedbackRepository.findMovieFeedbackSummariesByKeyword(keyword.trim());
        }

        int start = page * size;
        int end = Math.min(start + size, fullList.size());

        List<MovieFeedbackSummaryResponse> pagedList = start <= end ? fullList.subList(start, end) : List.of();

        return new PageImpl<>(pagedList, PageRequest.of(page, size), fullList.size());
    }


    @Override
    @Transactional
    public void deleteAdminReply(Long feedbackId) {
        Feedback feedback = feedbackRepository
                .findById(feedbackId)
                .orElseThrow(() -> new NotFoundException("Feedback không tồn tại"));

        feedback.setAdminReply(null);
        // Note: Removed duplicate line that was setting adminReply to null twice
        feedbackRepository.save(feedback);
    }
}