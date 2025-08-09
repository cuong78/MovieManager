package com.group5.movietheater.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.group5.movietheater.dto.request.FeedbackFilterRequest;
import com.group5.movietheater.dto.request.FeedbackReplyRequest;
import com.group5.movietheater.dto.request.FeedbackRequest;
import com.group5.movietheater.dto.response.FeedbackResponse;
import com.group5.movietheater.dto.response.MovieFeedbackSummaryResponse;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.entity.User;
import com.group5.movietheater.service.FeedbackService;
import com.group5.movietheater.service.UserService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/feedbacks")
@SecurityRequirement(name = "api")
@RequiredArgsConstructor
public class FeedbackController {

    // Constants to avoid duplicate literals
    private static final String PERM_FEEDBACK_MANAGE_ANY = "hasAnyAuthority('FEEDBACK_MANAGE')";
    private static final String PERM_FEEDBACK_MANAGE = "hasAuthority('FEEDBACK_MANAGE')";
    private static final String RESPONSE_CONTENT = "content";
    private static final String RESPONSE_CURRENT_PAGE = "currentPage";
    private static final String RESPONSE_TOTAL_ITEMS = "totalItems";
    private static final String RESPONSE_TOTAL_PAGES = "totalPages";
    private static final String ROLE_ADMIN = "ROLE_ADMIN";

    private final FeedbackService feedbackService;
    private final UserService userService;

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User currentUser = userService.findByUsername(username);
        return currentUser.getUserId();
    }

    @PostMapping("/{bookingId}")
    @PreAuthorize(PERM_FEEDBACK_MANAGE_ANY)
    public ResponseEntity<ResponseObject> createFeedback(
            @PathVariable String bookingId, @RequestBody FeedbackRequest request) {
        Long userId = getCurrentUserId(); // Implement your own method to get current user ID
        FeedbackResponse feedback = feedbackService.createFeedback(userId, bookingId, request);
        return ResponseEntity.ok(new ResponseObject(200, "Gửi phản hồi thành công", feedback));
    }

    @GetMapping("/movie/{movieId}")
    public ResponseEntity<ResponseObject> getMovieFeedbacks(
            @PathVariable Long movieId,
            @RequestParam(required = false) Integer rating,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<FeedbackResponse> feedbackPage = feedbackService.getFeedbacksByMovie(movieId, rating, page, size);

        Map<String, Object> response = new HashMap<>();
        response.put(RESPONSE_CONTENT, feedbackPage.getContent());
        response.put(RESPONSE_CURRENT_PAGE, feedbackPage.getNumber());
        response.put(RESPONSE_TOTAL_ITEMS, feedbackPage.getTotalElements());
        response.put(RESPONSE_TOTAL_PAGES, feedbackPage.getTotalPages());

        return ResponseEntity.ok(new ResponseObject(200, "Lấy phản hồi thành công", response));
    }

    @PostMapping("/{feedbackId}/reply")
    @PreAuthorize(PERM_FEEDBACK_MANAGE_ANY)
    public ResponseEntity<ResponseObject> replyToFeedback(
            @PathVariable Long feedbackId, @RequestBody FeedbackReplyRequest request) {
        FeedbackResponse feedback = feedbackService.replyToFeedback(feedbackId, request.getReply());
        return ResponseEntity.ok(new ResponseObject(200, "Phản hồi thành công", feedback));
    }

    @PostMapping("/{feedbackId}/hide")
    @PreAuthorize(PERM_FEEDBACK_MANAGE_ANY)
    public ResponseEntity<ResponseObject> hideFeedback(@PathVariable Long feedbackId) {
        feedbackService.hideFeedback(feedbackId);
        return ResponseEntity.ok(new ResponseObject(200, "Đã ẩn phản hồi", null));
    }

    @DeleteMapping("/{feedbackId}")
    @PreAuthorize(PERM_FEEDBACK_MANAGE_ANY)
    public ResponseEntity<ResponseObject> deleteFeedback(@PathVariable Long feedbackId) {
        feedbackService.deleteFeedback(feedbackId);
        return ResponseEntity.ok(new ResponseObject(200, "Đã xóa phản hồi", null));
    }

    @PostMapping("/movie/{movieId}/filter/{page}")
    @PreAuthorize(PERM_FEEDBACK_MANAGE)
    public ResponseEntity<ResponseObject> filterFeedbacksByMovie(
            @PathVariable Long movieId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestBody FeedbackFilterRequest request) {
        boolean isAdmin = SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                .anyMatch(auth -> ROLE_ADMIN.equals(auth.getAuthority()));

        Page<FeedbackResponse> result = feedbackService.filterFeedbacksByMovie(movieId, request, page, size, isAdmin);

        Map<String, Object> response = new HashMap<>();
        response.put(RESPONSE_CONTENT, result.getContent());
        response.put(RESPONSE_CURRENT_PAGE, result.getNumber());
        response.put(RESPONSE_TOTAL_ITEMS, result.getTotalElements());
        response.put(RESPONSE_TOTAL_PAGES, result.getTotalPages());

        return ResponseEntity.ok(new ResponseObject(200, "Lọc phản hồi thành công", response));
    }

    @PostMapping("/{feedbackId}/unhide")
    @PreAuthorize(PERM_FEEDBACK_MANAGE)
    public ResponseEntity<ResponseObject> unhideFeedback(@PathVariable Long feedbackId) {
        feedbackService.unhideFeedback(feedbackId);
        return ResponseEntity.ok(new ResponseObject(200, "Phản hồi đã được hiển thị lại", null));
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize(PERM_FEEDBACK_MANAGE)
    public ResponseEntity<?> getFeedbacksByUser(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<FeedbackResponse> feedbackPage = feedbackService.getFeedbacksByUser(userId, page, size);

        Map<String, Object> response = new HashMap<>();
        response.put(RESPONSE_CONTENT, feedbackPage.getContent());
        response.put(RESPONSE_CURRENT_PAGE, feedbackPage.getNumber());
        response.put(RESPONSE_TOTAL_ITEMS, feedbackPage.getTotalElements());
        response.put(RESPONSE_TOTAL_PAGES, feedbackPage.getTotalPages());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<?> getMyFeedbacks(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        String username = authentication.getName();
        Page<FeedbackResponse> feedbackPage = feedbackService.getFeedbacksByUsername(username, page, size);

        Map<String, Object> response = new HashMap<>();
        response.put(RESPONSE_CONTENT, feedbackPage.getContent());
        response.put(RESPONSE_CURRENT_PAGE, feedbackPage.getNumber());
        response.put(RESPONSE_TOTAL_ITEMS, feedbackPage.getTotalElements());
        response.put(RESPONSE_TOTAL_PAGES, feedbackPage.getTotalPages());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/movie-summary")
    @PreAuthorize(PERM_FEEDBACK_MANAGE)
    public ResponseEntity<ResponseObject> getMovieFeedbackSummary(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<MovieFeedbackSummaryResponse> summaryPage = feedbackService.getMovieFeedbackSummaries(keyword, page, size);

        Map<String, Object> response = new HashMap<>();
        response.put("content", summaryPage.getContent());
        response.put("currentPage", summaryPage.getNumber());
        response.put("totalItems", summaryPage.getTotalElements());
        response.put("totalPages", summaryPage.getTotalPages());

        return ResponseEntity.ok(new ResponseObject(200, "Lấy danh sách phim có feedback thành công", response));
    }

    @DeleteMapping("/{feedbackId}/admin-reply")
    @PreAuthorize(PERM_FEEDBACK_MANAGE_ANY)
    public ResponseEntity<ResponseObject> deleteAdminReply(@PathVariable Long feedbackId) {
        feedbackService.deleteAdminReply(feedbackId);
        return ResponseEntity.ok(new ResponseObject(200, "Đã xóa phản hồi của admin", null));
    }
}
