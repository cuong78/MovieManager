package com.group5.movietheater.serviceimpl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.data.domain.*;

import com.group5.movietheater.dto.request.FeedbackRequest;
import com.group5.movietheater.dto.response.FeedbackResponse;
import com.group5.movietheater.dto.response.MovieFeedbackSummaryResponse;
import com.group5.movietheater.entity.*;
import com.group5.movietheater.enums.BookingStatus;
import com.group5.movietheater.mapper.FeedbackMapper;
import com.group5.movietheater.repository.*;

class FeedbackServiceImplTest {

    @InjectMocks
    private FeedbackServiceImpl service;

    @Mock
    private FeedbackRepository feedbackRepo;

    @Mock
    private UserRepository userRepo;

    @Mock
    private BookingRepository bookingRepo;

    @Spy
    private FeedbackMapper mapper = FeedbackMapper.INSTANCE;

    @BeforeEach
    void init() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createFeedback_ValidData_ReturnsResponse() {
        Long userId = 1L;
        String bookingId = "B123";
        FeedbackRequest request = new FeedbackRequest(5, "Great");

        User user = new User();
        user.setUserId(userId);

        Booking booking = new Booking();
        booking.setBookingId(bookingId);
        booking.setUser(user);
        booking.setStatus(BookingStatus.PENDING);

        Movie movie = new Movie();
        movie.setMovieId(10L);

        when(userRepo.findById(userId)).thenReturn(Optional.of(user));
        when(bookingRepo.findById(bookingId)).thenReturn(Optional.of(booking));
        when(bookingRepo.findMovieByBookingId(bookingId)).thenReturn(Optional.of(movie));
        when(feedbackRepo.existsByBookingBookingId(bookingId)).thenReturn(false);
        when(feedbackRepo.save(any())).thenAnswer(i -> i.getArgument(0));

        FeedbackResponse response = service.createFeedback(userId, bookingId, request);
        assertEquals(5, response.getRating());
        verify(bookingRepo).save(booking);
    }

    @Test
    void getFeedbacksByMovie_WithRating_ReturnsPage() {
        Feedback fb = new Feedback();
        fb.setRating(4);
        fb.setUser(new User());
        fb.setMovie(new Movie());
        fb.setBooking(new Booking());

        Page<Feedback> page = new PageImpl<>(List.of(fb));
        when(feedbackRepo.findByMovie_MovieIdAndRatingAndHiddenFalse(1L, 4, PageRequest.of(0, 5, Sort.by("createdAt").descending())))
                .thenReturn(page);

        Page<FeedbackResponse> result = service.getFeedbacksByMovie(1L, 4, 0, 5);
        assertEquals(1, result.getTotalElements());
    }

    @Test
    void replyToFeedback_ValidId_ReturnsUpdatedFeedback() {
        Feedback fb = new Feedback();
        fb.setId(1L);
        fb.setUser(new User());
        fb.setMovie(new Movie());
        fb.setBooking(new Booking());

        when(feedbackRepo.findById(1L)).thenReturn(Optional.of(fb));
        when(feedbackRepo.save(any())).thenAnswer(i -> i.getArgument(0));

        FeedbackResponse response = service.replyToFeedback(1L, "Thanks");
        assertEquals("Thanks", response.getAdminReply());
    }

    @Test
    void hideFeedback_ValidId_Success() {
        Feedback fb = new Feedback();
        when(feedbackRepo.findById(1L)).thenReturn(Optional.of(fb));

        service.hideFeedback(1L);
        assertTrue(fb.isHidden());
        verify(feedbackRepo).save(fb);
    }

    @Test
    void deleteFeedback_ExistsById_Success() {
        when(feedbackRepo.existsById(1L)).thenReturn(true);
        service.deleteFeedback(1L);
        verify(feedbackRepo).deleteById(1L);
    }



    @Test
    void deleteAdminReply_ValidId_Success() {
        Feedback fb = new Feedback();
        fb.setAdminReply("Old");
        when(feedbackRepo.findById(1L)).thenReturn(Optional.of(fb));

        service.deleteAdminReply(1L);
        assertNull(fb.getAdminReply());
        verify(feedbackRepo).save(fb);
    }
}
