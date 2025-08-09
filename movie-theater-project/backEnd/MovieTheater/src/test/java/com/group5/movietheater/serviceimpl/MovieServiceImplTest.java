package com.group5.movietheater.serviceimpl;

 import com.group5.movietheater.constant.PredefinedRole;
 import com.group5.movietheater.dto.request.MovieRequest;
 import com.group5.movietheater.dto.response.*;
 import com.group5.movietheater.enums.MovieVersion;
 import com.group5.movietheater.entity.*;
 import com.group5.movietheater.exception.exceptions.BadRequestException;
 import com.group5.movietheater.exception.exceptions.ConflictException;
 import com.group5.movietheater.exception.exceptions.NotFoundException;
 import com.group5.movietheater.exception.exceptions.UnauthorizedException;
 import com.group5.movietheater.mapper.MovieMapper;
 import com.group5.movietheater.repository.*;
 import org.junit.jupiter.api.Test;
 import org.junit.jupiter.api.extension.ExtendWith;
 import org.mockito.InjectMocks;
 import org.mockito.Mock;
 import org.mockito.junit.jupiter.MockitoExtension;
 import org.springframework.dao.DataAccessException;
 import org.springframework.data.domain.Page;
 import org.springframework.data.domain.PageImpl;
 import org.springframework.data.domain.PageRequest;
 import org.springframework.data.domain.Pageable;
 import org.springframework.http.HttpStatus;

 import java.lang.reflect.InvocationTargetException;
 import java.lang.reflect.Method;
 import java.time.LocalDate;
 import java.time.LocalDateTime;
 import java.time.LocalTime;
 import java.util.*;

 import static org.junit.jupiter.api.Assertions.*;
 import static org.mockito.ArgumentMatchers.*;
 import static org.mockito.Mockito.*;

 @ExtendWith(MockitoExtension.class)
 public class MovieServiceImplTest {

    @Mock
    private MovieRepository movieRepo;

    @Mock
    private CinemaRoomRepository cinemaRoomRepo;

    @Mock
    private ShowtimeRepository showtimeRepo;

    @Mock
    private ShowtimeDetailRepository showtimeDetailRepository;

    @Mock
    private BookingRepository bookingRepo;

    @Mock
    private MovieMapper movieMapper;

    @Mock
    private PromotionRepository promotionRepository;

    @Mock
    private ActorRepository actorRepository;

    @Mock
    private GenreRepository genreRepository;

    @Mock
    private MovieActorRepository movieActorRepository;

    @Mock
    private MovieGenreRepository movieGenreRepository;

    @Mock
    private TokenServiceImpl tokenService;

    @InjectMocks
    private MovieServiceImpl movieService;

    private Movie createSampleMovie() {
        Movie movie = new Movie();
        movie.setMovieId(1L);
        movie.setTitle("Test Movie");
        movie.setReleaseDate(LocalDate.now());
        movie.setProductionCompany("Test Company");
        movie.setRunningTime("120");
        movie.setVersion(MovieVersion._2D);
        movie.setDirector("Test Director");
        movie.setTrailerUrl("http://example.com/trailer");
        movie.setDescription("Test Description");
        movie.setAgeRating("PG-13");
        movie.setPosterUrl("http://example.com/poster");
        movie.setRating(4.5);
        movie.setMovieGenres(new ArrayList<>());
        movie.setMovieActors(new ArrayList<>());
        movie.setShowtimes(new ArrayList<>());
        return movie;
    }

     private MovieRequest createSampleMovieRequest() {
         MovieRequest request = new MovieRequest();
         request.setTitle("Test Movie");
         request.setReleaseDate(LocalDate.now());
         request.setProductionCompany("Test Company");
         request.setRunningTime("120");
         request.setVersion(MovieVersion._2D);
         request.setDirector("Test Director");
         request.setTrailerUrl("http://example.com/trailer");
         request.setDescription("Test Description");
         request.setAgeRating("PG-13");
         request.setPosterUrl("http://example.com/poster");
         request.setRating(4.5);
         request.setActors(List.of("Actor 1", "Actor 2"));
         request.setGenres(List.of("Action", "Drama"));
         return request;
     }

    @Test
    void createMovie_Success() {
        // Arrange
        MovieRequest request = createSampleMovieRequest();
        Movie savedMovie = createSampleMovie();

        when(movieRepo.save(any(Movie.class))).thenReturn(savedMovie);
        when(movieRepo.findById(anyLong())).thenReturn(Optional.of(savedMovie));

        Actor actor1 = new Actor();
        actor1.setActorId(1L);
        actor1.setActorName("Actor 1");

        when(actorRepository.findByActorNameIgnoreCase("Actor 1")).thenReturn(Optional.of(actor1));
        when(actorRepository.findByActorNameIgnoreCase("Actor 2")).thenReturn(Optional.empty());
        when(actorRepository.save(any(Actor.class))).thenReturn(new Actor());

        Genre genre1 = new Genre();
        genre1.setGenreId(1L);
        genre1.setGenre("Action");

        when(genreRepository.findByGenreIgnoreCase("Action")).thenReturn(Optional.of(genre1));
        when(genreRepository.findByGenreIgnoreCase("Drama")).thenReturn(Optional.empty());
        when(genreRepository.save(any(Genre.class))).thenReturn(new Genre());

        MovieResponse movieResponse = new MovieResponse();
        movieResponse.setMovieId(1L);
        movieResponse.setTitle("Test Movie");

        when(movieMapper.toMovieResponse(any(Movie.class))).thenReturn(movieResponse);

        // Act
        ResponseObject response = movieService.createMovie(request);

        // Assert
        assertEquals(HttpStatus.CREATED.value(), response.getStatusCode());
        assertEquals("Movie created successfully!", response.getMessage());
        assertNotNull(response.getData());

        verify(movieRepo).save(any(Movie.class));
        verify(movieRepo).findById(anyLong());
        verify(actorRepository, times(2)).findByActorNameIgnoreCase(anyString());
        verify(actorRepository, times(1)).save(any(Actor.class));
        verify(genreRepository, times(2)).findByGenreIgnoreCase(anyString());
        verify(genreRepository, times(1)).save(any(Genre.class));
        verify(movieActorRepository, times(2)).save(any(MovieActor.class));
        verify(movieGenreRepository, times(2)).save(any(MovieGenre.class));
    }

    @Test
    void createMovie_InvalidRunningTime_ThrowsBadRequestException() {
        // Arrange
        MovieRequest request = createSampleMovieRequest();
        request.setRunningTime("abc"); // Invalid running time

        // Act & Assert
        assertThrows(BadRequestException.class, () -> movieService.createMovie(request));
        verify(movieRepo, never()).save(any(Movie.class));
    }

    @Test
    void createMovie_ZeroRunningTime_ThrowsBadRequestException() {
        // Arrange
        MovieRequest request = createSampleMovieRequest();
        request.setRunningTime("0"); // Invalid running time

        // Act & Assert
        assertThrows(BadRequestException.class, () -> movieService.createMovie(request));
        verify(movieRepo, never()).save(any(Movie.class));
    }

    @Test
    void updateMovie_Success() {
        // Arrange
        Long movieId = 1L;
        MovieRequest request = createSampleMovieRequest();
        Movie existingMovie = createSampleMovie();

        when(movieRepo.findById(movieId)).thenReturn(Optional.of(existingMovie));
        when(movieRepo.save(any(Movie.class))).thenReturn(existingMovie);

        Actor actor1 = new Actor();
        actor1.setActorId(1L);
        actor1.setActorName("Actor 1");

        when(actorRepository.findByActorNameIgnoreCase("Actor 1")).thenReturn(Optional.of(actor1));
        when(actorRepository.findByActorNameIgnoreCase("Actor 2")).thenReturn(Optional.empty());
        when(actorRepository.save(any(Actor.class))).thenReturn(new Actor());

        Genre genre1 = new Genre();
        genre1.setGenreId(1L);
        genre1.setGenre("Action");

        when(genreRepository.findByGenreIgnoreCase("Action")).thenReturn(Optional.of(genre1));
        when(genreRepository.findByGenreIgnoreCase("Drama")).thenReturn(Optional.empty());
        when(genreRepository.save(any(Genre.class))).thenReturn(new Genre());

        MovieResponse movieResponse = new MovieResponse();
        movieResponse.setMovieId(1L);
        movieResponse.setTitle("Test Movie");

        when(movieMapper.toMovieResponse(any(Movie.class))).thenReturn(movieResponse);

        // Act
        ResponseObject response = movieService.updateMovie(movieId, request);

        // Assert
        assertEquals(HttpStatus.CREATED.value(), response.getStatusCode());
        assertEquals("Movie updated successfully!", response.getMessage());
        assertNotNull(response.getData());

        verify(movieRepo, times(2)).findById(movieId);
        verify(movieRepo).save(any(Movie.class));
        verify(movieActorRepository).deleteByMovie(existingMovie);
        verify(movieGenreRepository).deleteByMovie(existingMovie);
    }

    @Test
    void updateMovie_MovieNotFound_ThrowsNotFoundException() {
        // Arrange
        Long movieId = 1L;
        MovieRequest request = createSampleMovieRequest();

        when(movieRepo.findById(movieId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(NotFoundException.class, () -> movieService.updateMovie(movieId, request));
        verify(movieRepo, never()).save(any(Movie.class));
    }

    @Test
    void deleteMovie_Success_NoShowtimes() {
        // Arrange
        Long movieId = 1L;
        Movie movie = createSampleMovie();
        movie.setShowtimes(new ArrayList<>());

        when(movieRepo.findByMovieIdAndDeletedIsFalse(movieId)).thenReturn(Optional.of(movie));
        when(movieRepo.save(any(Movie.class))).thenReturn(movie);

        // Act
        ResponseObject response = movieService.deleteMovie(movieId);

        // Assert
        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
        assertEquals("Movie soft deleted successfully", response.getMessage());
        assertTrue(movie.isDeleted());

        verify(movieRepo).findByMovieIdAndDeletedIsFalse(movieId);
        verify(movieRepo).save(movie);
    }

    @Test
    void deleteMovie_Success_WithShowtimesNoBookings() {
        // Arrange
        Long movieId = 1L;
        Movie movie = createSampleMovie();

        Showtime showtime = new Showtime();
        showtime.setShowTimeId(1L);

        ShowtimeDetail detail = new ShowtimeDetail();
        detail.setShowtimeDetailId(1L);
        detail.setTickets(new ArrayList<>());

        List<ShowtimeDetail> details = new ArrayList<>();
        details.add(detail);
        showtime.setShowtimeDetails(details);

        List<Showtime> showtimes = new ArrayList<>();
        showtimes.add(showtime);
        movie.setShowtimes(showtimes);

        when(movieRepo.findByMovieIdAndDeletedIsFalse(movieId)).thenReturn(Optional.of(movie));
        when(movieRepo.save(any(Movie.class))).thenReturn(movie);

        // Act
        ResponseObject response = movieService.deleteMovie(movieId);

        // Assert
        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
        assertEquals("Movie and associated showtimes soft deleted successfully", response.getMessage());
        assertTrue(movie.isDeleted());
        assertTrue(showtime.isDeleted());
        assertTrue(detail.isDeleted());

        verify(movieRepo).findByMovieIdAndDeletedIsFalse(movieId);
        verify(movieRepo).save(movie);
    }

    @Test
    void deleteMovie_WithBookings_ThrowsConflictException() {
        // Arrange
        Long movieId = 1L;
        Movie movie = createSampleMovie();

        Showtime showtime = new Showtime();
        showtime.setShowTimeId(1L);

        ShowtimeDetail detail = new ShowtimeDetail();
        detail.setShowtimeDetailId(1L);

        Ticket ticket = new Ticket();
        ticket.setTicketId(1L);

        List<Ticket> tickets = new ArrayList<>();
        tickets.add(ticket);
        detail.setTickets(tickets);

        List<ShowtimeDetail> details = new ArrayList<>();
        details.add(detail);
        showtime.setShowtimeDetails(details);

        List<Showtime> showtimes = new ArrayList<>();
        showtimes.add(showtime);
        movie.setShowtimes(showtimes);

        when(movieRepo.findByMovieIdAndDeletedIsFalse(movieId)).thenReturn(Optional.of(movie));

        // Act & Assert
        assertThrows(ConflictException.class, () -> movieService.deleteMovie(movieId));
        verify(movieRepo, never()).save(any(Movie.class));
    }

    @Test
    void deleteMovie_MovieNotFound_ThrowsNotFoundException() {
        // Arrange
        Long movieId = 1L;

        when(movieRepo.findByMovieIdAndDeletedIsFalse(movieId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(NotFoundException.class, () -> movieService.deleteMovie(movieId));
        verify(movieRepo, never()).save(any(Movie.class));
    }

    @Test
    void getAllMovies_Success() {
        // Arrange
        int page = 0;
        int size = 10;

        List<Movie> movies = new ArrayList<>();
        movies.add(createSampleMovie());

        Page<Movie> moviePage = new PageImpl<>(movies);

        when(movieRepo.findAll(PageRequest.of(page, size))).thenReturn(moviePage);

        MovieListResponse movieListResponse = new MovieListResponse();
        movieListResponse.setMovieId(1L);
        movieListResponse.setTitle("Test Movie");

        when(movieMapper.toMovieListResponse(any(Movie.class))).thenReturn(movieListResponse);

        // Act
        ResponseObject response = movieService.getAllMovies(page, size);

        // Assert
        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
        assertEquals("Movies retrieved successfully", response.getMessage());
        assertNotNull(response.getData());

        MovieListWithCountResponse data = (MovieListWithCountResponse) response.getData();
        assertEquals(1, data.getMovieCount());
        assertEquals(1, data.getMovies().size());

        verify(movieRepo).findAll(PageRequest.of(page, size));
        verify(movieMapper).toMovieListResponse(any(Movie.class));
    }

     @Test
     void getMovieById_Success() {
         // Arrange
         Long movieId = 1L;
         Movie movie = createSampleMovie();

         when(movieRepo.findById(movieId)).thenReturn(Optional.of(movie));

         MovieDetailResponse movieDetailResponse = new MovieDetailResponse();
         movieDetailResponse.setMovieId(1L);
         movieDetailResponse.setTitle("Test Movie");

         when(movieMapper.toMovieDetailResponse(movie)).thenReturn(movieDetailResponse);

         // Act
         ResponseObject response = movieService.getMovieDetailById(movieId);

         // Assert
         assertEquals(HttpStatus.OK.value(), response.getStatusCode());
         assertEquals("Movie found successfully", response.getMessage());
         assertNotNull(response.getData());

         MovieDetailResponse data = (MovieDetailResponse) response.getData();
         assertEquals(1L, data.getMovieId());
         assertEquals("Test Movie", data.getTitle());

         verify(movieRepo).findById(movieId);
         verify(movieMapper).toMovieDetailResponse(movie);
     }

    @Test
    void getMovieById_MovieNotFound_ThrowsNotFoundException() {
        // Arrange
        Long movieId = 1L;

        when(movieRepo.findById(movieId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(NotFoundException.class, () -> movieService.getMovieDetailById(movieId));
        verify(movieRepo).findById(movieId);
        verify(movieMapper, never()).toMovieResponse(any(Movie.class));
    }

    @Test
    void getMovieDetailById_Success() {
        // Arrange
        Long movieId = 1L;
        Movie movie = createSampleMovie();

        when(movieRepo.findById(movieId)).thenReturn(Optional.of(movie));

        MovieDetailResponse movieDetailResponse = new MovieDetailResponse();
        movieDetailResponse.setMovieId(1L);
        movieDetailResponse.setTitle("Test Movie");

        when(movieMapper.toMovieDetailResponse(movie)).thenReturn(movieDetailResponse);

        // Act
        ResponseObject response = movieService.getMovieDetailById(movieId);

        // Assert
        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
        assertEquals("Movie found successfully", response.getMessage());
        assertNotNull(response.getData());

        MovieDetailResponse data = (MovieDetailResponse) response.getData();
        assertEquals(1L, data.getMovieId());
        assertEquals("Test Movie", data.getTitle());

        verify(movieRepo).findById(movieId);
        verify(movieMapper).toMovieDetailResponse(movie);
    }

    @Test
    void getMovieDetailById_MovieNotFound_ThrowsNotFoundException() {
        // Arrange
        Long movieId = 1L;

        when(movieRepo.findById(movieId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(NotFoundException.class, () -> movieService.getMovieDetailById(movieId));
        verify(movieRepo).findById(movieId);
        verify(movieMapper, never()).toMovieDetailResponse(any(Movie.class));
    }

    @Test
    void getUpcomingMovies_Success() {
        // Arrange
        int page = 0;
        int size = 10;

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime tomorrow = LocalDate.now().plusDays(1).atTime(LocalTime.MAX);

        Movie movie = createSampleMovie();

        ShowtimeDetail detail = new ShowtimeDetail();
        detail.setStartTime(now.plusHours(2));

        Showtime showtime = new Showtime();
        showtime.setMovie(movie);
        detail.setShowtime(showtime);

        List<ShowtimeDetail> details = new ArrayList<>();
        details.add(detail);

        when(showtimeDetailRepository.findByStartTimeBetween(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(details);

        UpcomingMovieResponse upcomingMovieResponse = new UpcomingMovieResponse();
        upcomingMovieResponse.setMovieId(1L);
        upcomingMovieResponse.setTitle("Test Movie");
        upcomingMovieResponse.setShowtimes(new ArrayList<>());

        when(movieMapper.toUpcomingMovieResponse(eq(movie), anyList()))
                .thenReturn(upcomingMovieResponse);

        // Act
        ResponseObject response = movieService.getUpcomingMovies(page, size);

        // Assert
        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
        assertEquals("Upcoming movies retrieved successfully", response.getMessage());
        assertNotNull(response.getData());

        UpcomingMovieListWithCountResponse data = (UpcomingMovieListWithCountResponse) response.getData();
        assertEquals(1, data.getMovieCount());
        assertEquals(1, data.getMovies().size());

        verify(showtimeDetailRepository).findByStartTimeBetween(any(LocalDateTime.class), any(LocalDateTime.class));
        verify(movieMapper).toUpcomingMovieResponse(eq(movie), anyList());
    }

    @Test
    void getMoviesWithBookingCount_Success() {
        // Arrange
        int page = 0;
        int size = 10;

        Movie movie = createSampleMovie();
        Object[] result = new Object[]{movie, 5L};
        List<Object[]> results = new ArrayList<>();
        results.add(result);

        Page<Object[]> resultPage = new PageImpl<>(results);

        when(bookingRepo.findMoviesWithBookingCountFromReleaseDate(any(Pageable.class)))
                .thenReturn(resultPage);

        // Act
        ResponseObject response = movieService.getMoviesWithBookingCount(page, size);

        // Assert
        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
        assertEquals("Movies with booking counts retrieved successfully", response.getMessage());
        assertNotNull(response.getData());

        List<MovieBookingCountResponse> data = (List<MovieBookingCountResponse>) response.getData();
        assertEquals(1, data.size());
        assertEquals(1L, data.get(0).getMovieId());
        assertEquals("Test Movie", data.get(0).getTitle());
        assertEquals(5L, data.get(0).getBookingCount());

        verify(bookingRepo).findMoviesWithBookingCountFromReleaseDate(any(Pageable.class));
    }

     @Test
     void getMoviesWithBookingCount_InvalidPagination_ThrowsBadRequestException() {
         // Arrange
         int page = -1;
         int size = 10;

         // Act + Assert
         BadRequestException exception = assertThrows(
                 BadRequestException.class,
                 () -> movieService.getMoviesWithBookingCount(page, size)
         );

         assertEquals("Page number cannot be negative", exception.getMessage());
         verify(bookingRepo, never()).findMoviesWithBookingCountFromReleaseDate(any(Pageable.class));
     }

    @Test
    void getMoviePageCount_Success() {
        // Arrange
        int size = 10;
        long totalMovies = 25;

        when(movieRepo.count()).thenReturn(totalMovies);

        // Act
        ResponseObject response = movieService.getMoviePageCount(size);

        // Assert
        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
        assertEquals("Total pages for movies", response.getMessage());
        assertEquals(3, response.getData());

        verify(movieRepo).count();
    }

    @Test
    void getMoviePageCount_InvalidSize_ThrowsBadRequestException() {
        // Arrange
        int size = 0;

        // Act & Assert
        assertThrows(BadRequestException.class, () -> movieService.getMoviePageCount(size));
        verify(movieRepo, never()).count();
    }

    @Test
    void getMoviesWithoutShowtimes_Success() {
        // Arrange
        int page = 0;
        int size = 10;

        Movie movie = createSampleMovie();
        List<Movie> movies = new ArrayList<>();
        movies.add(movie);

        Page<Movie> moviePage = new PageImpl<>(movies);

        when(movieRepo.findMoviesWithoutAnyShowtimes(any(Pageable.class)))
                .thenReturn(moviePage);

        UpcomingMovieResponse upcomingMovieResponse = new UpcomingMovieResponse();
        upcomingMovieResponse.setMovieId(1L);
        upcomingMovieResponse.setTitle("Test Movie");
        upcomingMovieResponse.setShowtimes(new ArrayList<>());

        when(movieMapper.toUpcomingMovieResponse(eq(movie), anyList()))
                .thenReturn(upcomingMovieResponse);

        // Act
        ResponseObject response = movieService.getMoviesWithoutShowtimes(page, size);

        // Assert
        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
        assertEquals("Movies without showtimes retrieved successfully", response.getMessage());
        assertNotNull(response.getData());

        UpcomingMovieListWithCountResponse data = (UpcomingMovieListWithCountResponse) response.getData();
        assertEquals(1, data.getMovieCount());
        assertEquals(1, data.getMovies().size());

        verify(movieRepo).findMoviesWithoutAnyShowtimes(any(Pageable.class));
        verify(movieMapper).toUpcomingMovieResponse(eq(movie), anyList());
    }

    @Test
    void getMoviesWithoutShowtimes_InvalidPagination_ThrowsBadRequestException() {
        // Arrange
        int page = -1;
        int size = 10;

        // Act & Assert
        assertThrows(BadRequestException.class, () -> movieService.getMoviesWithoutShowtimes(page, size));
        verify(movieRepo, never()).findMoviesWithoutAnyShowtimes(any(Pageable.class));
    }

     @Test
     void getMoviesWithoutShowtimes_DefaultPagination_Success() {
         // Arrange
         Movie movie = createSampleMovie();
         List<Movie> movies = new ArrayList<>();
         movies.add(movie);

         Pageable pageable = PageRequest.of(0, 10);
         Page<Movie> moviePage = new PageImpl<>(movies, pageable, movies.size());

         when(movieRepo.findMoviesWithoutAnyShowtimes(any(Pageable.class)))
                 .thenReturn(moviePage);

         UpcomingMovieResponse upcomingMovieResponse = new UpcomingMovieResponse();
         upcomingMovieResponse.setMovieId(1L);
         upcomingMovieResponse.setTitle("Test Movie");
         upcomingMovieResponse.setShowtimes(new ArrayList<>());

         when(movieMapper.toUpcomingMovieResponse(eq(movie), anyList()))
                 .thenReturn(upcomingMovieResponse);

         // Act
         ResponseObject response = movieService.getMoviesWithoutShowtimes(pageable.getPageNumber(), pageable.getPageSize());

         // Assert
         assertEquals(HttpStatus.OK.value(), response.getStatusCode());
         assertEquals("Movies without showtimes retrieved successfully", response.getMessage());
         assertNotNull(response.getData());

         verify(movieRepo).findMoviesWithoutAnyShowtimes(any(Pageable.class));
     }

    @Test
    void searchMovies_Success_Customer() {
        // Arrange
        String keyword = "test";
        String type = "UpComing";
        int page = 0;
        int size = 10;
        Set<String> roleNames = new HashSet<>();
        roleNames.add(PredefinedRole.MEMBER_ROLE);

        Movie movie = createSampleMovie();
        List<Movie> movies = new ArrayList<>();
        movies.add(movie);

        Page<Movie> moviePage = new PageImpl<>(movies);

        when(movieRepo.searchByKeyword(eq(keyword), any(Pageable.class)))
                .thenReturn(moviePage);

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime tomorrow = LocalDate.now().plusDays(1).atTime(LocalTime.MAX);

        ShowtimeDetail detail = new ShowtimeDetail();
        detail.setStartTime(now.plusHours(2));

        Showtime showtime = new Showtime();
        showtime.setMovie(movie);
        detail.setShowtime(showtime);

        List<ShowtimeDetail> details = new ArrayList<>();
        details.add(detail);

        when(showtimeDetailRepository.findByStartTimeBetween(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(details);

        SearchMovieResponse searchMovieResponse = new SearchMovieResponse();
        searchMovieResponse.setMovieId(1L);
        searchMovieResponse.setTitle("Test Movie");

        when(movieMapper.toSearchMovieResponse(eq(movie), anyList()))
                .thenReturn(searchMovieResponse);

        // Act
        ResponseObject response = movieService.searchMovies(keyword, type, page, size, roleNames);

        // Assert
        assertEquals(HttpStatus.OK.value(), response.getStatusCode());
        assertEquals("Search results for customer", response.getMessage());
        assertNotNull(response.getData());

        verify(movieRepo).searchByKeyword(eq(keyword), any(Pageable.class));
        verify(showtimeDetailRepository).findByStartTimeBetween(any(LocalDateTime.class), any(LocalDateTime.class));
        verify(movieMapper).toSearchMovieResponse(eq(movie), anyList());
    }

     @Test
     void searchMovies_Success_Admin() {
         // Arrange
         String keyword = "test";
         String type = "UpComing";
         int page = 0;
         int size = 10;
         Set<String> roleNames = new HashSet<>();
         roleNames.add(PredefinedRole.ADMIN_ROLE);

         // Sample movie
         Movie movie = createSampleMovie(); // createSampleMovie() nên tạo movieId = 1
         List<Movie> movies = List.of(movie);
         Page<Movie> moviePage = new PageImpl<>(movies);

         // Mock search
         when(movieRepo.searchByKeyword(eq(keyword), any(Pageable.class)))
                 .thenReturn(moviePage);

         // Mock getUpcomingMovieIds() (gọi showtimeDetailRepo)
         ShowtimeDetail detail = mock(ShowtimeDetail.class);
         Showtime showtime = mock(Showtime.class);
         when(detail.getShowtime()).thenReturn(showtime);
         when(showtime.getMovie()).thenReturn(movie);
         when(showtimeDetailRepository.findByStartTimeBetween(any(), any()))
                 .thenReturn(List.of(detail));

         // Mock mapping
         MovieResponse movieResponse = new MovieResponse();
         movieResponse.setMovieId(1L);
         movieResponse.setTitle("Test Movie");
         when(movieMapper.toMovieResponse(movie)).thenReturn(movieResponse);

         // Act
         ResponseObject response = movieService.searchMovies(keyword, type, page, size, roleNames);

         // Assert
         assertEquals(HttpStatus.OK.value(), response.getStatusCode());
         assertEquals("Search results for admin", response.getMessage());
         assertInstanceOf(List.class, response.getData());

         List<?> responseData = (List<?>) response.getData();
         assertEquals(1, responseData.size());

         verify(movieRepo).searchByKeyword(eq(keyword), any(Pageable.class));
         verify(movieMapper).toMovieResponse(movie);
     }


     @Test
    void searchMovies_InvalidType_ThrowsBadRequestException() {
        // Arrange
        String keyword = "test";
        String type = "Invalid";
        int page = 0;
        int size = 10;
        Set<String> roleNames = new HashSet<>();
        roleNames.add(PredefinedRole.MEMBER_ROLE);

        // Act & Assert
        assertThrows(BadRequestException.class, () -> movieService.searchMovies(keyword, type, page, size,
 roleNames));
        verify(movieRepo, never()).searchByKeyword(anyString(), any(Pageable.class));
    }

    @Test
    void searchMovies_InvalidPagination_ThrowsBadRequestException() {
        // Arrange
        String keyword = "test";
        String type = "UpComing";
        int page = -1;
        int size = 10;
        Set<String> roleNames = new HashSet<>();
        roleNames.add(PredefinedRole.MEMBER_ROLE);

        // Act & Assert
        assertThrows(BadRequestException.class, () -> movieService.searchMovies(keyword, type, page, size,
 roleNames));
        verify(movieRepo, never()).searchByKeyword(anyString(), any(Pageable.class));
    }

    @Test
    void searchMovies_UnauthorizedRole_ThrowsUnauthorizedException() {
        // Arrange
        String keyword = "test";
        String type = "UpComing";
        int page = 0;
        int size = 10;
        Set<String> roleNames = new HashSet<>();
        roleNames.add("UNKNOWN_ROLE");

        Movie movie = createSampleMovie();
        List<Movie> movies = new ArrayList<>();
        movies.add(movie);

        Page<Movie> moviePage = new PageImpl<>(movies);

        when(movieRepo.searchByKeyword(eq(keyword), any(Pageable.class)))
                .thenReturn(moviePage);

        // Act & Assert
        assertThrows(UnauthorizedException.class, () -> movieService.searchMovies(keyword, type, page, size,
 roleNames));

        verify(movieRepo).searchByKeyword(eq(keyword), any(Pageable.class));
    }

     @Test
     void createMovie_NegativeRunningTime_ThrowsBadRequestException() {
         MovieRequest request = createSampleMovieRequest();
         request.setRunningTime("-120"); // Số phút âm

         assertThrows(BadRequestException.class, () -> movieService.createMovie(request));
         verify(movieRepo, never()).save(any(Movie.class));
     }

     @Test
     void updateMovie_NegativeRunningTime_ThrowsBadRequestException() {
         Long movieId = 1L;
         MovieRequest request = createSampleMovieRequest();
         request.setRunningTime("-120"); // Số phút âm

         assertThrows(BadRequestException.class, () -> movieService.updateMovie(movieId, request));
         verify(movieRepo, never()).save(any(Movie.class));
     }

     @Test
     void getMoviesWithBookingCount_EmptyResult() {
         int page = 0;
         int size = 10;

         when(bookingRepo.findMoviesWithBookingCountFromReleaseDate(any(Pageable.class)))
                 .thenReturn(new PageImpl<>(Collections.emptyList()));

         ResponseObject response = movieService.getMoviesWithBookingCount(page, size);

         assertEquals(HttpStatus.OK.value(), response.getStatusCode());
         assertTrue(((List<?>) response.getData()).isEmpty());
     }

     @Test
     void getMoviePageCount_ZeroMovies() {
         int size = 10;
         when(movieRepo.count()).thenReturn(0L);

         ResponseObject response = movieService.getMoviePageCount(size);

         assertEquals(HttpStatus.OK.value(), response.getStatusCode());
         assertEquals(0, response.getData());
     }

     @Test
     void searchMovies_ComingSoon_Customer() {
         String keyword = "test";
         String type = "ComingSoon";
         int page = 0;
         int size = 10;
         Set<String> roleNames = Set.of(PredefinedRole.MEMBER_ROLE);

         Movie movie = createSampleMovie();
         Page<Movie> moviePage = new PageImpl<>(List.of(movie));

         when(movieRepo.searchByKeyword(eq(keyword), any(Pageable.class)))
                 .thenReturn(moviePage);

         // Mock để movie không có trong danh sách upcoming
         when(showtimeDetailRepository.findByStartTimeBetween(any(), any()))
                 .thenReturn(Collections.emptyList());

         ResponseObject response = movieService.searchMovies(keyword, type, page, size, roleNames);

         assertEquals(HttpStatus.OK.value(), response.getStatusCode());
         assertEquals("Search results for customer", response.getMessage());
     }

     @Test
     void searchMovies_ComingSoon_Admin() {
         String keyword = "test";
         String type = "ComingSoon";
         int page = 0;
         int size = 10;
         Set<String> roleNames = Set.of(PredefinedRole.ADMIN_ROLE);

         Movie movie = createSampleMovie();
         Page<Movie> moviePage = new PageImpl<>(List.of(movie));

         when(movieRepo.searchByKeyword(eq(keyword), any(Pageable.class)))
                 .thenReturn(moviePage);

         // Mock để movie không có trong danh sách upcoming
         when(showtimeDetailRepository.findByStartTimeBetween(any(), any()))
                 .thenReturn(Collections.emptyList());

         ResponseObject response = movieService.searchMovies(keyword, type, page, size, roleNames);

         assertEquals(HttpStatus.OK.value(), response.getStatusCode());
         assertEquals("Search results for admin", response.getMessage());
     }

     @Test
     void createMovie_EmptyActorsList() {
         MovieRequest request = createSampleMovieRequest();
         request.setActors(Collections.emptyList()); // Danh sách diễn viên rỗng

         Movie savedMovie = createSampleMovie();
         when(movieRepo.save(any(Movie.class))).thenReturn(savedMovie);
         when(movieRepo.findById(anyLong())).thenReturn(Optional.of(savedMovie));

         ResponseObject response = movieService.createMovie(request);

         assertEquals(HttpStatus.CREATED.value(), response.getStatusCode());
         verify(actorRepository, never()).findByActorNameIgnoreCase(anyString());
         verify(actorRepository, never()).save(any(Actor.class));
     }

     @Test
     void deleteMovie_WithEmptyShowtimeDetails() {
         Long movieId = 1L;
         Movie movie = createSampleMovie();

         Showtime showtime = new Showtime();
         showtime.setShowTimeId(1L);
         showtime.setShowtimeDetails(new ArrayList<>());

         movie.setShowtimes(List.of(showtime));

         when(movieRepo.findByMovieIdAndDeletedIsFalse(movieId)).thenReturn(Optional.of(movie));

         ResponseObject response = movieService.deleteMovie(movieId);

         assertEquals(HttpStatus.OK.value(), response.getStatusCode());
         assertTrue(movie.isDeleted());
         assertTrue(showtime.isDeleted());
     }


     @Test
     void getUpcomingMovies_NullStartTime() {
         int page = 0;
         int size = 10;

         Movie movie = createSampleMovie();
         Showtime showtime = new Showtime();
         showtime.setMovie(movie);

         ShowtimeDetail detail = new ShowtimeDetail();
         detail.setStartTime(null); // deliberately set to null
         detail.setShowtime(showtime);

         when(showtimeDetailRepository.findByStartTimeBetween(any(), any()))
                 .thenReturn(List.of(detail));

         // Expect NullPointerException
         assertThrows(NullPointerException.class, () -> movieService.getUpcomingMovies(page, size));
     }

     @Test
     void getUpcomingMovies_DuplicateShowtimes() throws Exception {
         Movie movie = createSampleMovie();

        Showtime showtime1 = new Showtime();
        showtime1.setMovie(movie);
        ShowtimeDetail detail1 = new ShowtimeDetail();
        detail1.setStartTime(LocalDateTime.now().plusHours(1));
        detail1.setShowtime(showtime1);

        Showtime showtime2 = new Showtime();
        showtime2.setMovie(movie);
        ShowtimeDetail detail2 = new ShowtimeDetail();
        detail2.setStartTime(LocalDateTime.now().plusHours(2));
        detail2.setShowtime(showtime2);

        List<ShowtimeDetail> details = List.of(detail1, detail2);

        UpcomingMovieResponse mockResponse = new UpcomingMovieResponse();
        mockResponse.setMovieId(movie.getMovieId());
        mockResponse.setTitle(movie.getTitle());
        mockResponse.setShowtimes(List.of(detail1.getStartTime(), detail2.getStartTime()));
        when(movieMapper.toUpcomingMovieResponse(eq(movie), anyList())).thenReturn(mockResponse);

        Method method = movieService.getClass().getDeclaredMethod("getLongUpcomingMovieResponseMap", List.class);
        method.setAccessible(true);

        assertDoesNotThrow(() -> {
            @SuppressWarnings("unchecked")
            Map<Long, UpcomingMovieResponse> result = (Map<Long, UpcomingMovieResponse>) method.invoke(movieService, details);
            assertNotNull(result);
            assertTrue(result.containsKey(movie.getMovieId()));
            assertEquals(movie.getTitle(), result.get(movie.getMovieId()).getTitle());
        });
     }


     private boolean invokeHasBookedShowtimesByReflection(Object service, Movie movie) {
         try {
             Method method = service.getClass().getDeclaredMethod("invokeHasBookedShowtimes", Movie.class);
             method.setAccessible(true);
             return (boolean) method.invoke(service, movie);
         } catch (Exception e) {
             throw new RuntimeException("Failed to invoke method invokeHasBookedShowtimes via reflection", e);
         }
     }

 }
