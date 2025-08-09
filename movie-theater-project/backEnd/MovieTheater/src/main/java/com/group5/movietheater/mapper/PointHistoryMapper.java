package com.group5.movietheater.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import com.group5.movietheater.dto.response.PointHistoryResponse;
import com.group5.movietheater.entity.PointHistory;

@Mapper
public interface PointHistoryMapper {
    PointHistoryMapper INSTANCE = Mappers.getMapper(PointHistoryMapper.class);

    @Mapping(source = "user.userId", target = "userId")
    @Mapping(source = "user.fullName", target = "userFullName")
    PointHistoryResponse toDto(PointHistory pointHistory);
}
