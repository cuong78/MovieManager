package com.group5.movietheater.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.group5.movietheater.dto.request.CinemaRoomRequest;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.service.CinemaRoomService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/cinema-room")
@SecurityRequirement(name = "api")
@RequiredArgsConstructor
public class CinemaRoomController {

    private final CinemaRoomService cinemaRoomService;
    private static final String AUTH_MANAGE   = "hasAnyAuthority('CINEMAROOM_MANAGE')";
    private static final String AUTH_CREATE   = "hasAnyAuthority('CINEMAROOM_CREATE')";
    private static final String AUTH_UPDATE   = "hasAnyAuthority('CINEMAROOM_UPDATE')";
    private static final String AUTH_DELETE   = "hasAnyAuthority('CINEMAROOM_DELETE')";


    @GetMapping("")
    @PreAuthorize(AUTH_MANAGE)
    public ResponseEntity<ResponseObject> getAllCinemaRooms() {
        return cinemaRoomService.getAllCinemaRooms();
    }

    @PostMapping("")
    @PreAuthorize(AUTH_CREATE)
    public ResponseEntity<ResponseObject> createCinemaRoom(@RequestBody(required = false) CinemaRoomRequest request) {
        return cinemaRoomService.createCinemaRoom(request);
    }

    @GetMapping("/{id}")
    @PreAuthorize(AUTH_MANAGE)
    public ResponseEntity<ResponseObject> getCinemaRoomById(@PathVariable() Long id) {
        return cinemaRoomService.getCinemaRoomById(id);
    }

    @GetMapping("/detail/{id}")
    @PreAuthorize(AUTH_MANAGE)
    public ResponseEntity<ResponseObject> getDetailById(@PathVariable() Long id) {
        return cinemaRoomService.getCinemaRoomDetailById(id);
    }

    @GetMapping("/page-count")
    @PreAuthorize(AUTH_MANAGE)
    public ResponseEntity<ResponseObject> getCinemaRoomPageCount(@RequestParam(defaultValue = "10") int size) {
        return cinemaRoomService.getCinemaRoomPageCount(size);
    }

    @PutMapping("/{id}")
    @PreAuthorize(AUTH_MANAGE)
    public ResponseEntity<ResponseObject> updateCinemaRoom(
            @PathVariable(required = false) Long id, @RequestBody(required = false) CinemaRoomRequest request) {
        return cinemaRoomService.updateCinemaRoom(id, request);
    }

    @PatchMapping("/{id}")
    @PreAuthorize(AUTH_MANAGE)
    public ResponseEntity<ResponseObject> deleteCinemaRoom(@PathVariable Long id) {
        return cinemaRoomService.deleteCinemaRoom(id);
    }
}
