package com.group5.movietheater.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import com.group5.movietheater.dto.request.FeedbackRequest;
import com.group5.movietheater.dto.response.FeedbackResponse;
import com.group5.movietheater.entity.Feedback;

@Mapper
public interface FeedbackMapper {
    FeedbackMapper INSTANCE = Mappers.getMapper(FeedbackMapper.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "movie", ignore = true)
    @Mapping(target = "booking", ignore = true)
    @Mapping(target = "adminReply", ignore = true)
    @Mapping(target = "hidden", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Feedback feedbackRequestToFeedback(FeedbackRequest request);

    @Mapping(source = "user.userId", target = "userId")
    @Mapping(source = "user.fullName", target = "fullName")
    @Mapping(source = "movie.movieId", target = "movieId")
    @Mapping(source = "booking.bookingId", target = "bookingId")
    FeedbackResponse feedbackToFeedbackResponse(Feedback feedback);
}
