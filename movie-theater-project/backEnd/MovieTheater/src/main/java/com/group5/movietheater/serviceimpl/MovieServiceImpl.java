package com.group5.movietheater.serviceimpl;

import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

import com.group5.movietheater.dto.response.MovieListResponse;
import com.group5.movietheater.dto.response.MovieListWithCountResponse;
import com.group5.movietheater.dto.response.MovieResponse;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.dto.response.MovieDetailResponse;
import com.group5.movietheater.dto.response.UpcomingMovieResponse;
import com.group5.movietheater.dto.response.UpcomingMovieListWithCountResponse;
import com.group5.movietheater.dto.response.MovieBookingCountResponse;
import com.group5.movietheater.dto.response.SearchMovieResponse;
import com.group5.movietheater.dto.response.SearchMovieCountResponse;
import com.group5.movietheater.entity.Actor;
import com.group5.movietheater.entity.Movie;
import com.group5.movietheater.entity.MovieActor;
import com.group5.movietheater.entity.MovieGenre;
import com.group5.movietheater.entity.Genre;
import com.group5.movietheater.entity.ShowtimeDetail;
import com.group5.movietheater.exception.exceptions.BadRequestException;
import com.group5.movietheater.exception.exceptions.ConflictException;
import com.group5.movietheater.exception.exceptions.NotFoundException;
import com.group5.movietheater.exception.exceptions.UnauthorizedException;
import com.group5.movietheater.repository.ActorRepository;
import com.group5.movietheater.repository.BookingRepository;
import com.group5.movietheater.repository.MovieRepository;
import com.group5.movietheater.repository.ShowtimeDetailRepository;
import com.group5.movietheater.repository.GenreRepository;
import com.group5.movietheater.repository.MovieActorRepository;
import com.group5.movietheater.repository.MovieGenreRepository;
import jakarta.transaction.Transactional;

import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;

import com.group5.movietheater.constant.PredefinedRole;
import com.group5.movietheater.dto.request.MovieRequest;
import com.group5.movietheater.mapper.MovieMapper;
import com.group5.movietheater.service.MovieService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class MovieServiceImpl implements MovieService {

    private static final String MOVIE_NOT_FOUND = "Movie not found";
    private static final String UPCOMING = "UpComing";
    private static final String COMING_SOON = "ComingSoon";
    
    // Cache constants
    private static final String CACHE_MOVIES_UPCOMING = "movies:upcoming";
    private static final String CACHE_MOVIES_SEARCH = "movies:search";
    private static final String CACHE_MOVIES_DETAIL = "movies:detail";
    private static final String CACHE_MOVIES_ALL = "movies:all";

    private final MovieRepository movieRepo;
    private final ShowtimeDetailRepository showtimeDetailRepo;
    private final BookingRepository bookingRepo;
    private final MovieMapper movieMapper;
    private final ActorRepository actorRepo;
    private final GenreRepository genreRepo;
    private final MovieActorRepository movieActorRepo;
    private final MovieGenreRepository movieGenreRepo;

    @Override
    @Transactional
    @CacheEvict(value = {CACHE_MOVIES_UPCOMING, CACHE_MOVIES_SEARCH, CACHE_MOVIES_DETAIL, CACHE_MOVIES_ALL}, allEntries = true)
    public ResponseObject createMovie(MovieRequest req) {
        validateRunningTime(req.getRunningTime());
        Movie movie = buildMovieEntity(req);
        Movie savedMovie = movieRepo.save(movie);

        processActors(req.getActors(), savedMovie);
        processGenres(req.getGenres(), savedMovie);

        MovieResponse response = movieMapper.toMovieResponse(movieRepo
                .findById(savedMovie.getMovieId())
                .orElseThrow(() -> new NotFoundException(MOVIE_NOT_FOUND + " after creation")));
        return new ResponseObject(HttpStatus.CREATED.value(), "Movie created successfully!", response);
    }

    private Movie buildMovieEntity(MovieRequest req) {
        Movie movie = new Movie();
        movie.setTitle(req.getTitle());
        movie.setReleaseDate(req.getReleaseDate());
        movie.setProductionCompany(req.getProductionCompany());
        movie.setRunningTime(req.getRunningTime());
        movie.setVersion(req.getVersion());
        movie.setDirector(req.getDirector());
        movie.setTrailerUrl(req.getTrailerUrl());
        movie.setDescription(req.getDescription());
        movie.setAgeRating(req.getAgeRating());
        movie.setPosterUrl(req.getPosterUrl());
        movie.setRating(req.getRating());
        movie.setPurchasePrice(req.getPurchasePrice());
        movie.setPurchaseDate(req.getPurchaseDate());
        movie.setMovieGenres(new ArrayList<>());
        movie.setMovieActors(new ArrayList<>());
        movie.setShowtimes(new ArrayList<>());
        return movie;
    }

    private void validateRunningTime(String runningTime) {
        if (!runningTime.matches("\\d+")) {
            throw new BadRequestException("Running time must contain only digits");
        }
        try {
            int minutes = Integer.parseInt(runningTime);
            if (minutes <= 0) {
                throw new BadRequestException("Running time must be greater than 0");
            }
        } catch (NumberFormatException e) {
            throw new BadRequestException("Invalid running time format", e);
        }
    }

    @Override
    @Transactional
    @CacheEvict(value = {CACHE_MOVIES_UPCOMING, CACHE_MOVIES_SEARCH, CACHE_MOVIES_DETAIL, CACHE_MOVIES_ALL}, allEntries = true)
    public ResponseObject updateMovie(Long id, MovieRequest request) {
        validateRunningTime(request.getRunningTime());
        Movie movie = movieRepo.findById(id).orElseThrow(() -> new NotFoundException(MOVIE_NOT_FOUND));

        updateMovieFields(movie, request);
        Movie updatedMovie = movieRepo.save(movie);

        updateAssociations(request, updatedMovie);

        MovieResponse response = movieMapper.toMovieResponse(movieRepo
                .findById(updatedMovie.getMovieId())
                .orElseThrow(() -> new NotFoundException(MOVIE_NOT_FOUND + " after update")));
        return new ResponseObject(HttpStatus.CREATED.value(), "Movie updated successfully!", response);
    }

    private void updateMovieFields(Movie movie, MovieRequest request) {
        movie.setTitle(request.getTitle());
        movie.setReleaseDate(request.getReleaseDate());
        movie.setProductionCompany(request.getProductionCompany());
        movie.setDirector(request.getDirector());
        movie.setRunningTime(request.getRunningTime());
        movie.setVersion(request.getVersion());
        movie.setTrailerUrl(request.getTrailerUrl());
        movie.setDescription(request.getDescription());
        movie.setAgeRating(request.getAgeRating());
        movie.setPosterUrl(request.getPosterUrl());
        movie.setRating(request.getRating());
        movie.setPurchasePrice(request.getPurchasePrice());
        movie.setPurchaseDate(request.getPurchaseDate());
    }

    private void updateAssociations(MovieRequest request, Movie movie) {
        movieActorRepo.deleteByMovie(movie);
        movieGenreRepo.deleteByMovie(movie);

        processActors(request.getActors(), movie);
        processGenres(request.getGenres(), movie);
    }

    private void processActors(List<String> actorNames, Movie movie) {
        if (actorNames == null || actorNames.isEmpty()) return;

        actorNames.stream()
                .map(String::trim)
                .filter(name -> !name.isEmpty())
                .distinct()
                .forEach(name -> {
                    Actor actor = actorRepo.findByActorNameIgnoreCase(name).orElseGet(() -> {
                        Actor newActor = new Actor();
                        newActor.setActorName(name);
                        return actorRepo.save(newActor);
                    });

                    MovieActor movieActor = new MovieActor();
                    movieActor.setMovie(movie);
                    movieActor.setActor(actor);
                    movieActorRepo.save(movieActor);
                });
    }

    private void processGenres(List<String> genreNames, Movie movie) {
        if (genreNames == null || genreNames.isEmpty()) return;

        genreNames.stream()
                .map(String::trim)
                .filter(name -> !name.isEmpty())
                .distinct()
                .forEach(name -> {
                    Genre genre = genreRepo.findByGenreIgnoreCase(name).orElseGet(() -> {
                        Genre newGenre = new Genre();
                        newGenre.setGenre(name);
                        return genreRepo.save(newGenre);
                    });

                    MovieGenre movieGenre = new MovieGenre();
                    movieGenre.setMovie(movie);
                    movieGenre.setGenre(genre);
                    movieGenreRepo.save(movieGenre);
                });
    }

    @Override
    @Transactional
    @CacheEvict(value = {CACHE_MOVIES_UPCOMING, CACHE_MOVIES_SEARCH, CACHE_MOVIES_DETAIL, CACHE_MOVIES_ALL}, allEntries = true)
    public ResponseObject deleteMovie(Long id) {
        Movie movie =
                movieRepo.findByMovieIdAndDeletedIsFalse(id).orElseThrow(() -> new NotFoundException(MOVIE_NOT_FOUND));

        if (hasBookedShowtimes(movie)) {
            throw new ConflictException("Cannot delete movie: it has booked showtimes");
        }

        softDeleteMovieAndShowtimes(movie);
        String message = movie.getShowtimes().isEmpty()
                ? "Movie soft deleted successfully"
                : "Movie and associated showtimes soft deleted successfully";

        return new ResponseObject(HttpStatus.OK.value(), message, null);
    }

    private boolean hasBookedShowtimes(Movie movie) {
        return movie.getShowtimes().stream()
                .flatMap(showtime -> showtime.getShowtimeDetails().stream())
                .anyMatch(detail -> !detail.getTickets().isEmpty());
    }

    private void softDeleteMovieAndShowtimes(Movie movie) {
        movie.setDeleted(true);
        movie.getShowtimes().forEach(showtime -> {
            showtime.setDeleted(true);
            showtime.getShowtimeDetails().forEach(detail -> detail.setDeleted(true));
        });
        movieRepo.save(movie);
    }

    @Override
    @Cacheable(value = CACHE_MOVIES_ALL, 
               key = "#page + ':' + #size",
               condition = "#page <= 10 && (#size == 10 || #size == 20 || #size == 50)")
    public ResponseObject getAllMovies(int page, int size) {
        Page<Movie> moviePage = movieRepo.findAll(PageRequest.of(page, size));
        List<MovieListResponse> movieResponses = moviePage.getContent().stream()
                .map(movieMapper::toMovieListResponse)
                .toList();

        MovieListWithCountResponse response = MovieListWithCountResponse.builder()
                .movies(movieResponses)
                .movieCount(moviePage.getTotalElements())
                .build();

        return new ResponseObject(HttpStatus.OK.value(), "Movies retrieved successfully", response);
    }

    @Override
    @Cacheable(value = CACHE_MOVIES_DETAIL, key = "#id")
    public ResponseObject getMovieDetailById(Long id) {
        Movie movie =
                movieRepo.findById(id).orElseThrow(() -> new NotFoundException(MOVIE_NOT_FOUND + " with id: " + id));

        MovieDetailResponse response = movieMapper.toMovieDetailResponse(movie);
        return new ResponseObject(HttpStatus.OK.value(), "Movie found successfully", response);
    }

    @Override
    @Cacheable(value = CACHE_MOVIES_UPCOMING, key = "#page + ':' + #size")
    public ResponseObject getUpcomingMovies(int page, int size) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime endOfTomorrow = LocalDate.now().plusDays(1).atTime(LocalTime.MAX);

        List<ShowtimeDetail> details = showtimeDetailRepo.findByStartTimeBetween(now, endOfTomorrow);
        Map<Long, UpcomingMovieResponse> movieMap = getLongUpcomingMovieResponseMap(details);

        List<UpcomingMovieResponse> upcomingMovies = movieMap.values().stream()
                .peek(m -> m.getShowtimes().sort(Comparator.naturalOrder()))
                .sorted(Comparator.comparing(m -> m.getShowtimes().get(0)))
                .toList();

        int totalMovies = upcomingMovies.size();
        int fromIndex = Math.min(page * size, totalMovies);
        int toIndex = Math.min(fromIndex + size, totalMovies);
        List<UpcomingMovieResponse> pagedMovies = upcomingMovies.subList(fromIndex, toIndex);

        UpcomingMovieListWithCountResponse response = UpcomingMovieListWithCountResponse.builder()
                .movies(pagedMovies)
                .movieCount(totalMovies)
                .build();

        return new ResponseObject(HttpStatus.OK.value(), "Upcoming movies retrieved successfully", response);
    }

    /**
     * Build upcoming movie response map using stream operations to avoid object instantiation in loops
     * Fixes: AvoidInstantiatingObjectsInLoops
     */
    private Map<Long, UpcomingMovieResponse> getLongUpcomingMovieResponseMap(List<ShowtimeDetail> details) {
        // Group showtime details by movie ID
        Map<Long, List<LocalDateTime>> movieShowtimes = details.stream()
                .collect(Collectors.groupingBy(
                        detail -> detail.getShowtime().getMovie().getMovieId(),
                        Collectors.mapping(ShowtimeDetail::getStartTime, Collectors.toList())
                ));

        // Create UpcomingMovieResponse for each movie
        return movieShowtimes.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> {
                            // Get the movie from the first detail with this movie ID
                            Movie movie = details.stream()
                                    .filter(detail -> detail.getShowtime().getMovie().getMovieId().equals(entry.getKey()))
                                    .findFirst()
                                    .map(detail -> detail.getShowtime().getMovie())
                                    .orElseThrow(() -> new RuntimeException("Movie not found for ID: " + entry.getKey()));

                            return movieMapper.toUpcomingMovieResponse(movie, entry.getValue());
                        }
                ));
    }

    @Override
    public ResponseObject getMoviesWithBookingCount(int page, int size) {
        validatePagination(page, size);

        Page<Object[]> moviesWithCountPage =
                bookingRepo.findMoviesWithBookingCountFromReleaseDate(PageRequest.of(page, size));

        List<MovieBookingCountResponse> movieResponses = moviesWithCountPage.getContent().stream()
                .map(this::mapToBookingCountResponse)
                .toList();

        return new ResponseObject(
                HttpStatus.OK.value(), "Movies with booking counts retrieved successfully", movieResponses);
    }


    @SuppressWarnings("PMD.UseVarargs") // Array parameter required for JPA query result mapping
    private MovieBookingCountResponse mapToBookingCountResponse(Object[] result) {
        Movie movie = (Movie) result[0];
        Long bookingCount = ((Number) result[1]).longValue();

        return MovieBookingCountResponse.builder()
                .movieId(movie.getMovieId())
                .title(movie.getTitle())
                .releaseDate(movie.getReleaseDate())
                .posterUrl(movie.getPosterUrl())
                .bookingCount(bookingCount)
                .build();
    }

    @Override
    public ResponseObject getMoviePageCount(int size) {
        if (size <= 0) {
            throw new BadRequestException("Size must be greater than 0");
        }

        long totalMovies = movieRepo.count();
        int totalPages = (int) Math.ceil((double) totalMovies / size);

        return new ResponseObject(HttpStatus.OK.value(), "Total pages for movies", totalPages);
    }

    @Override
    public ResponseObject getMoviesWithoutShowtimes(int page, int size) {
        validatePagination(page, size);

        Page<Movie> moviesPage = movieRepo.findMoviesWithoutAnyShowtimes(PageRequest.of(page, size));
        List<Movie> moviesWithoutShowtimes = new ArrayList<>(moviesPage.getContent());

        moviesWithoutShowtimes.sort((m1, m2) -> {
            if (m1.getReleaseDate() == null && m2.getReleaseDate() == null) return 0;
            if (m1.getReleaseDate() == null) return 1;
            if (m2.getReleaseDate() == null) return -1;
            return m2.getReleaseDate().compareTo(m1.getReleaseDate());
        });

        List<UpcomingMovieResponse> upcomingMovies = moviesWithoutShowtimes.stream()
                .map(movie -> movieMapper.toUpcomingMovieResponse(movie, Collections.emptyList()))
                .toList();

        UpcomingMovieListWithCountResponse response = UpcomingMovieListWithCountResponse.builder()
                .movies(upcomingMovies)
                .movieCount(upcomingMovies.size())
                .build();

        return new ResponseObject(HttpStatus.OK.value(), "Movies without showtimes retrieved successfully", response);
    }

    @Override
    @Cacheable(value = CACHE_MOVIES_SEARCH, 
               key = "#keyword + ':' + #type", 
               condition = "#keyword != null && #keyword.length() > 2 && #page <= 3",
               unless = "#result.getData() == null || ((org.springframework.data.domain.Page)#result.getData()).isEmpty()")
    public ResponseObject searchMovies(String keyword, String type, int page, int size, Set<String> roleNames) {
        if (log.isDebugEnabled()) {
            log.debug("Received roles: {}", roleNames);
        }
        if (roleNames == null || roleNames.isEmpty()) {
            throw new UnauthorizedException("Role information is missing");
        }
        validateSearchParams(page, size, type);
        Pageable pageable = PageRequest.of(page, size);

        Page<Movie> moviePage = findMoviesByKeyword(keyword, pageable);
        Set<Long> upcomingMovieIds = getUpcomingMovieIds();

        List<Movie> filteredMovies = filterMoviesByType(moviePage.getContent(), type, upcomingMovieIds);
        return buildSearchResponse(filteredMovies, moviePage.getTotalElements(), roleNames);
    }

    private Page<Movie> findMoviesByKeyword(String keyword, Pageable pageable) {
        String trimmedKeyword = keyword.trim();
        Page<Movie> moviePage = movieRepo.searchByKeyword(trimmedKeyword, pageable);
        if (moviePage.isEmpty()) throw new NotFoundException("No movies found for keyword: " + trimmedKeyword);
        return moviePage;
    }

    private Set<Long> getUpcomingMovieIds() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime endOfTomorrow = LocalDate.now().plusDays(1).atTime(LocalTime.MAX);

        return showtimeDetailRepo.findByStartTimeBetween(now, endOfTomorrow).stream()
                .map(detail -> detail.getShowtime().getMovie().getMovieId())
                .collect(Collectors.toSet());
    }

    private List<Movie> filterMoviesByType(List<Movie> movies, String type, Set<Long> upcomingIds) {
        return movies.stream()
                .filter(movie -> UPCOMING.equals(type) == upcomingIds.contains(movie.getMovieId()))
                .toList();
    }

    private void validateSearchParams(int page, int size, String type) {
        if (page < 0 || size <= 0) throw new BadRequestException("Invalid pagination");
        if (!UPCOMING.equals(type) && !COMING_SOON.equals(type)) {
            throw new BadRequestException("Invalid type: " + type);
        }
    }

    private ResponseObject buildSearchResponse(List<Movie> movies, long totalCount, Set<String> roleNames) {
        if (isCustomer(roleNames)) {
            List<SearchMovieResponse> responses =
                    movies.stream().map(this::buildSearchMovieResponse).toList();

            SearchMovieCountResponse response = new SearchMovieCountResponse(responses, totalCount);
            return new ResponseObject(HttpStatus.OK.value(), "Search results for customer", response);
        }

        if (roleNames.contains(PredefinedRole.ADMIN_ROLE)) {
            List<MovieResponse> responses =
                    movies.stream().map(movieMapper::toMovieResponse).toList();
            return new ResponseObject(HttpStatus.OK.value(), "Search results for admin", responses);
        }

        throw new UnauthorizedException("Unauthorized access");
    }

    @Override
    public ResponseObject searchAllMoviesForAdmin(String keyword, int page, int size) {
        validatePagination(page, size);
        
        Pageable pageable = PageRequest.of(page, size);
        String trimmedKeyword = keyword.trim();
        
        Page<Movie> moviePage = movieRepo.searchByKeyword(trimmedKeyword, pageable);
        
        if (moviePage.isEmpty()) {
            throw new NotFoundException("No movies found for keyword: " + trimmedKeyword);
        }
        
        // Trả về tất cả movies với đầy đủ thông tin cho admin, không filter theo showtime
        List<MovieListResponse> responses = moviePage.getContent().stream()
                .map(movieMapper::toMovieListResponse)
                .toList();
        
        MovieListWithCountResponse response = MovieListWithCountResponse.builder()
                .movies(responses)
                .movieCount(moviePage.getTotalElements())
                .build();
        
        return new ResponseObject(HttpStatus.OK.value(), "All movies search results for admin", response);
    }

    private boolean isCustomer(Set<String> roles) {
        return roles.contains(PredefinedRole.MEMBER_ROLE) || roles.contains(PredefinedRole.NOTMEMBER_ROLE);
    }

    private SearchMovieResponse buildSearchMovieResponse(Movie movie) {
        List<LocalDateTime> showtimes = movie.getShowtimes().stream()
                .filter(showtime -> !showtime.isDeleted())
                .flatMap(showtime -> showtime.getShowtimeDetails().stream())
                .filter(detail -> !detail.isDeleted())
                .map(ShowtimeDetail::getStartTime)
                .toList();

        return movieMapper.toSearchMovieResponse(movie, showtimes);
    }

    private void validatePagination(int page, int size) {
        if (page < 0) throw new BadRequestException("Page number cannot be negative");
        if (size <= 0) throw new BadRequestException("Page size must be greater than 0");
    }
}