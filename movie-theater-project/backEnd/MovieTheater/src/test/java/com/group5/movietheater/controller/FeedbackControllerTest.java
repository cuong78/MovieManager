package com.group5.movietheater.controller;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;
import com.group5.movietheater.dto.request.FeedbackFilterRequest;
import com.group5.movietheater.dto.request.FeedbackReplyRequest;
import com.group5.movietheater.dto.request.FeedbackRequest;
import com.group5.movietheater.dto.response.FeedbackResponse;
import com.group5.movietheater.dto.response.MovieFeedbackSummaryResponse;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.entity.User;
import com.group5.movietheater.service.FeedbackService;
import com.group5.movietheater.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@MockitoSettings(strictness = Strictness.LENIENT)
@ExtendWith(MockitoExtension.class)
class FeedbackControllerTest {

    @InjectMocks
    private FeedbackController controller;

    @Mock
    private FeedbackService feedbackService;

    @Mock
    private UserService userService;

    private void mockAuthWithUsername(String username) {
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn(username);

        SecurityContext ctx = mock(SecurityContext.class);
        when(ctx.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(ctx);
    }

    @SuppressWarnings("unchecked")
    private void mockAuthWithAuthority(String authority) {
        GrantedAuthority grantedAuthority = (GrantedAuthority) () -> authority;

        Authentication authentication = mock(Authentication.class);
        when(authentication.getName()).thenReturn("testuser");

        when(authentication.getAuthorities()).thenReturn((Collection) Collections.singletonList(grantedAuthority));

        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(context);
    }

    @Test
    void createFeedback_ReturnsResponse() {
        mockAuthWithUsername("user1");
        User user = new User(); user.setUserId(1L);
        when(userService.findByUsername("user1")).thenReturn(user);

        FeedbackRequest request = new FeedbackRequest();
        FeedbackResponse response = new FeedbackResponse();
        when(feedbackService.createFeedback(1L, "BK001", request)).thenReturn(response);

        ResponseEntity<ResponseObject> res = controller.createFeedback("BK001", request);
        assertEquals("Gửi phản hồi thành công", res.getBody().getMessage());
    }

    @Test
    void getMovieFeedbacks_ReturnsPage() {
        Page<FeedbackResponse> page = new PageImpl<>(List.of(new FeedbackResponse()));
        when(feedbackService.getFeedbacksByMovie(10L, null, 0, 10)).thenReturn(page);

        ResponseEntity<ResponseObject> res = controller.getMovieFeedbacks(10L, null, 0, 10);
        assertEquals("Lấy phản hồi thành công", res.getBody().getMessage());
    }


    @Test
    void replyToFeedback_ReturnsSuccess() {
        FeedbackReplyRequest request = new FeedbackReplyRequest();
        request.setReply("Thanks");
        FeedbackResponse response = new FeedbackResponse();

        when(feedbackService.replyToFeedback(1L, "Thanks")).thenReturn(response);
        ResponseEntity<ResponseObject> res = controller.replyToFeedback(1L, request);
        assertEquals("Phản hồi thành công", res.getBody().getMessage());
    }

    @Test
    void hideFeedback_ReturnsSuccess() {
        doNothing().when(feedbackService).hideFeedback(2L);
        ResponseEntity<ResponseObject> res = controller.hideFeedback(2L);
        assertEquals("Đã ẩn phản hồi", res.getBody().getMessage());
    }

    @Test
    void deleteFeedback_ReturnsSuccess() {
        doNothing().when(feedbackService).deleteFeedback(5L);
        ResponseEntity<ResponseObject> res = controller.deleteFeedback(5L);
        assertEquals("Đã xóa phản hồi", res.getBody().getMessage());
    }

    @Test
    void filterFeedbacksByMovie_Admin_ReturnsPage() {
        mockAuthWithAuthority("ROLE_ADMIN");

        Page<FeedbackResponse> page = new PageImpl<>(List.of(new FeedbackResponse()));
        when(feedbackService.filterFeedbacksByMovie(eq(3L), any(), eq(0), eq(10), eq(true))).thenReturn(page);

        FeedbackFilterRequest req = new FeedbackFilterRequest();
        ResponseEntity<ResponseObject> res = controller.filterFeedbacksByMovie(3L, 0, 10, req);
        assertEquals("Lọc phản hồi thành công", res.getBody().getMessage());
    }


    @Test
    void unhideFeedback_ReturnsSuccess() {
        doNothing().when(feedbackService).unhideFeedback(9L);
        ResponseEntity<ResponseObject> res = controller.unhideFeedback(9L);
        assertEquals("Phản hồi đã được hiển thị lại", res.getBody().getMessage());
    }

    @Test
    void getFeedbacksByUser_ReturnsPage() {
        Page<FeedbackResponse> page = new PageImpl<>(List.of(new FeedbackResponse()));
        when(feedbackService.getFeedbacksByUser(4L, 0, 10)).thenReturn(page);

        ResponseEntity<?> res = controller.getFeedbacksByUser(4L, 0, 10);
        assertTrue(res.getBody() instanceof Map);
    }


    @Test
    void getMyFeedbacks_ReturnsPage() {
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("me");

        Page<FeedbackResponse> page = new PageImpl<>(List.of(new FeedbackResponse()));
        when(feedbackService.getFeedbacksByUsername("me", 0, 10)).thenReturn(page);

        ResponseEntity<?> res = controller.getMyFeedbacks(auth, 0, 10);
        assertTrue(res.getBody() instanceof Map);
    }


    @Test
    void getMovieFeedbackSummary_ReturnsPage() {
        MovieFeedbackSummaryResponse summary = new MovieFeedbackSummaryResponse(1L, "Inception", 4.5, 10);
        Page<MovieFeedbackSummaryResponse> page = new PageImpl<>(List.of(summary));
        when(feedbackService.getMovieFeedbackSummaries("a", 0, 10)).thenReturn(page);

        ResponseEntity<ResponseObject> res = controller.getMovieFeedbackSummary("a", 0, 10);
        assertEquals("Lấy danh sách phim có feedback thành công", res.getBody().getMessage());
        assertNotNull(res.getBody().getData());
    }



    @Test
    void deleteAdminReply_ReturnsSuccess() {
        doNothing().when(feedbackService).deleteAdminReply(99L);
        ResponseEntity<ResponseObject> res = controller.deleteAdminReply(99L);
        assertEquals("Đã xóa phản hồi của admin", res.getBody().getMessage());
    }
}
