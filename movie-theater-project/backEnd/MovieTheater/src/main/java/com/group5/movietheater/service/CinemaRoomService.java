package com.group5.movietheater.service;

import org.springframework.http.ResponseEntity;

import com.group5.movietheater.dto.request.CinemaRoomRequest;
import com.group5.movietheater.dto.response.ResponseObject;

public interface CinemaRoomService {
    ResponseEntity<ResponseObject> getAllCinemaRooms();

    ResponseEntity<ResponseObject> createCinemaRoom(CinemaRoomRequest request);

    ResponseEntity<ResponseObject> getCinemaRoomById(Long id);

    ResponseEntity<ResponseObject> getCinemaRoomPageCount(int size);

    ResponseEntity<ResponseObject> updateCinemaRoom(Long id, CinemaRoomRequest request);

    ResponseEntity<ResponseObject> getCinemaRoomDetailById(Long id);

    ResponseEntity<ResponseObject> deleteCinemaRoom(Long id);
}
