package com.group5.movietheater.serviceimpl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.group5.movietheater.dto.request.ShowtimeRequest;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.dto.response.ShowtimeResponse;
import com.group5.movietheater.entity.CinemaRoom;
import com.group5.movietheater.entity.Movie;
import com.group5.movietheater.entity.Showtime;
import com.group5.movietheater.repository.CinemaRoomRepository;
import com.group5.movietheater.repository.MovieRepository;
import com.group5.movietheater.repository.ShowtimeRepository;
import com.group5.movietheater.repository.TicketRepository;
import com.group5.movietheater.service.ShowtimeService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ShowtimeServiceImpl implements ShowtimeService {

    private final ShowtimeRepository showtimeRepository;
    private final MovieRepository movieRepository;
    private final CinemaRoomRepository cinemaRoomRepository;
    private final TicketRepository ticketRepository;

    @Transactional
    @Override
    public ResponseObject createShowtime(ShowtimeRequest request) {
        try {
            // Validate movie exists and is not deleted
            Movie movie = movieRepository
                    .findById(request.getMovieId())
                    .orElseThrow(() -> new RuntimeException("Movie not found with ID: " + request.getMovieId()));

            if (movie.isDeleted()) {
                return ResponseObject.builder()
                        .statusCode(HttpStatus.BAD_REQUEST.value())
                        .message("Cannot create showtime for deleted movie")
                        .build();
            }

            // Validate cinema room exists
            CinemaRoom cinemaRoom = cinemaRoomRepository
                    .findById(request.getCinemaRoomId())
                    .orElseThrow(
                            () -> new RuntimeException("Cinema room not found with ID: " + request.getCinemaRoomId()));

            boolean exists = showtimeRepository.existsByMovieMovieIdAndCinemaRoomCinemaRoomIdAndDeletedFalse(
                    request.getMovieId(), request.getCinemaRoomId());

            if (exists) {
                return ResponseObject.builder()
                        .statusCode(HttpStatus.CONFLICT.value())
                        .message("Movie already exists in this room")
                        .build();
            }

            // Create showtime
            Showtime showtime = Showtime.builder()
                    .movie(movie)
                    .cinemaRoom(cinemaRoom)
                    .deleted(false)
                    .build();

            showtime = showtimeRepository.save(showtime);

            // Create response DTO
            ShowtimeResponse response = new ShowtimeResponse(
                    showtime.getShowTimeId(),
                    showtime.getMovie().getMovieId(),
                    showtime.getMovie().getTitle(),
                    showtime.getCinemaRoom().getCinemaRoomId(),
                    showtime.getCinemaRoom().getRoomName(),
                    showtime.isDeleted());

            return ResponseObject.builder()
                    .statusCode(HttpStatus.CREATED.value())
                    .message("Showtime created successfully")
                    .data(response)
                    .build();

        } catch (Exception e) {
            return ResponseObject.builder()
                    .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
                    .message("Error creating showtime: " + e.getMessage())
                    .build();
        }
    }

    @Override
    public ResponseObject getShowtimeById(Long id) {
        try {
            Showtime showtime = showtimeRepository
                    .findById(id)
                    .orElseThrow(() -> new RuntimeException("Showtime not found with ID: " + id));

            if (showtime.isDeleted()) {
                return ResponseObject.builder()
                        .statusCode(HttpStatus.NOT_FOUND.value())
                        .message("Showtime not found")
                        .build();
            }

            ShowtimeResponse response = new ShowtimeResponse(
                    showtime.getShowTimeId(),
                    showtime.getMovie().getMovieId(),
                    showtime.getMovie().getTitle(),
                    showtime.getCinemaRoom().getCinemaRoomId(),
                    showtime.getCinemaRoom().getRoomName(),
                    showtime.isDeleted());

            return ResponseObject.builder()
                    .statusCode(HttpStatus.OK.value())
                    .message("Showtime retrieved successfully")
                    .data(response)
                    .build();

        } catch (Exception e) {
            return ResponseObject.builder()
                    .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
                    .message("Error retrieving showtime: " + e.getMessage())
                    .build();
        }
    }

    @Override
    public ResponseObject getAllShowtimes() {
        try {
            List<Showtime> showtimes = showtimeRepository.findByDeletedFalse();

            List<ShowtimeResponse> responses = showtimes.stream()
                    .map(showtime -> new ShowtimeResponse(
                            showtime.getShowTimeId(),
                            showtime.getMovie().getMovieId(),
                            showtime.getMovie().getTitle(),
                            showtime.getCinemaRoom().getCinemaRoomId(),
                            showtime.getCinemaRoom().getRoomName(),
                            showtime.isDeleted()))
                    .toList();

            return ResponseObject.builder()
                    .statusCode(HttpStatus.OK.value())
                    .message("Showtimes retrieved successfully")
                    .data(responses)
                    .build();

        } catch (Exception e) {
            return ResponseObject.builder()
                    .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
                    .message("Error retrieving showtimes: " + e.getMessage())
                    .build();
        }
    }

    @Override
    public ResponseObject getShowtimesByMovieId(Long movieId) {
        try {
            List<Showtime> showtimes = showtimeRepository.findByMovieMovieIdAndDeletedFalse(movieId);

            List<ShowtimeResponse> responses = showtimes.stream()
                    .map(showtime -> new ShowtimeResponse(
                            showtime.getShowTimeId(),
                            showtime.getMovie().getMovieId(),
                            showtime.getMovie().getTitle(),
                            showtime.getCinemaRoom().getCinemaRoomId(),
                            showtime.getCinemaRoom().getRoomName(),
                            showtime.isDeleted()))
                    .toList();

            return ResponseObject.builder()
                    .statusCode(HttpStatus.OK.value())
                    .message("Showtimes for movie retrieved successfully")
                    .data(responses)
                    .build();

        } catch (Exception e) {
            return ResponseObject.builder()
                    .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
                    .message("Error retrieving showtimes for movie: " + e.getMessage())
                    .build();
        }
    }

    @Override
    public ResponseObject getShowtimesByCinemaRoomId(Long cinemaRoomId) {
        try {
            List<Showtime> showtimes = showtimeRepository.findByCinemaRoomCinemaRoomIdAndDeletedFalse(cinemaRoomId);

            List<ShowtimeResponse> responses = showtimes.stream()
                    .map(showtime -> new ShowtimeResponse(
                            showtime.getShowTimeId(),
                            showtime.getMovie().getMovieId(),
                            showtime.getMovie().getTitle(),
                            showtime.getCinemaRoom().getCinemaRoomId(),
                            showtime.getCinemaRoom().getRoomName(),
                            showtime.isDeleted()))
                    .toList();

            return ResponseObject.builder()
                    .statusCode(HttpStatus.OK.value())
                    .message("Showtimes for cinema room retrieved successfully")
                    .data(responses)
                    .build();

        } catch (Exception e) {
            return ResponseObject.builder()
                    .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
                    .message("Error retrieving showtimes for cinema room: " + e.getMessage())
                    .build();
        }
    }

    @Transactional
    @Override
    public ResponseObject deleteShowtime(Long id) {
        try {
            Showtime showtime = showtimeRepository
                    .findById(id)
                    .orElseThrow(() -> new RuntimeException("Showtime not found with ID: " + id));

            boolean hasFutureBookings = showtime.getShowtimeDetails().stream()
                    .filter(detail -> !detail.isDeleted())
                    .anyMatch(detail -> detail.getEndTime().isAfter(LocalDateTime.now())
                            && !ticketRepository.findByShowtimeDetail(detail).isEmpty());

            if (hasFutureBookings) {
                return ResponseObject.builder()
                        .statusCode(HttpStatus.CONFLICT.value())
                        .message("Cannot delete showtime with future bookings")
                        .build();
            }

            showtime.setDeleted(true);
            showtimeRepository.save(showtime);

            return ResponseObject.builder()
                    .statusCode(HttpStatus.OK.value())
                    .message("Showtime deleted successfully")
                    .build();

        } catch (Exception e) {
            return ResponseObject.builder()
                    .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
                    .message("Error deleting showtime: " + e.getMessage())
                    .build();
        }
    }
}
