 package com.group5.movietheater.controller;

 import com.fasterxml.jackson.databind.ObjectMapper;
 import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
 import com.group5.movietheater.constant.PredefinedRole;
 import com.group5.movietheater.dto.request.MovieRequest;
 import com.group5.movietheater.dto.response.ResponseObject;
 import com.group5.movietheater.enums.MovieVersion;
 import com.group5.movietheater.service.MovieService;
 import com.group5.movietheater.service.ShowtimeDetailService;
 import org.junit.jupiter.api.BeforeEach;
 import org.junit.jupiter.api.Test;
 import org.mockito.InjectMocks;
 import org.mockito.Mock;
 import org.mockito.MockitoAnnotations;
 import org.springframework.http.HttpStatus;
 import org.springframework.http.MediaType;
 import org.springframework.security.core.Authentication;
 import org.springframework.security.core.GrantedAuthority;
 import org.springframework.security.core.authority.SimpleGrantedAuthority;
 import org.springframework.security.core.context.SecurityContext;
 import org.springframework.security.core.context.SecurityContextHolder;
 import org.springframework.test.web.servlet.MockMvc;
 import org.springframework.test.web.servlet.setup.MockMvcBuilders;

 import java.math.BigDecimal;
 import java.time.LocalDate;
 import java.util.*;

 import static org.mockito.ArgumentMatchers.*;
 import static org.mockito.Mockito.*;
 import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
 import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

 public class MovieControllerTest {

     private MockMvc mockMvc;

     @Mock
     private MovieService movieService;

     @Mock
     private ShowtimeDetailService showtimeDetailService;

     @Mock
     private SecurityContext securityContext;

     @Mock
     private Authentication authentication;

     @InjectMocks
     private MovieController movieController;

     private ObjectMapper objectMapper = new ObjectMapper();

     @BeforeEach
     void setUp() {
         MockitoAnnotations.openMocks(this);
         mockMvc = MockMvcBuilders.standaloneSetup(movieController).build();

         // Setup security context
         when(securityContext.getAuthentication()).thenReturn(authentication);
         SecurityContextHolder.setContext(securityContext);
         objectMapper = new ObjectMapper();
         objectMapper.registerModule(new JavaTimeModule());
     }

     @Test
     void testCreateMovie_Success() throws Exception {
         // Arrange
         MovieRequest request = new MovieRequest();
         request.setTitle("Inception");
         request.setReleaseDate(LocalDate.of(2010, 7, 16));
         request.setProductionCompany("Warner Bros");
         request.setRunningTime("148 minutes");
         request.setVersion(MovieVersion._3D); // enum tồn tại
         request.setDirector("Christopher Nolan");
         request.setActors(List.of("Leonardo DiCaprio"));
         request.setGenres(List.of("Action", "Sci-Fi"));
         request.setTrailerUrl("https://example.com/trailer");
         request.setDescription("A mind-bending thriller.");
         request.setAgeRating("PG-13");
         request.setPosterUrl("https://example.com/poster.jpg");
         request.setRating(8.8);
         request.setPurchasePrice(new BigDecimal("1000000.00"));
         request.setPurchaseDate(LocalDate.of(2010, 6, 1));

         ResponseObject responseObject = new ResponseObject(HttpStatus.CREATED.value(), "Movie created successfully", null);
         when(movieService.createMovie(any(MovieRequest.class))).thenReturn(responseObject);

         // Act & Assert
         mockMvc.perform(post("/api/movies")
                         .contentType(MediaType.APPLICATION_JSON)
                         .content(objectMapper.writeValueAsString(request)))
                 .andExpect(status().isCreated())
                 .andExpect(jsonPath("$.statusCode").value(HttpStatus.CREATED.value()))
                 .andExpect(jsonPath("$.message").value("Movie created successfully"));

         verify(movieService, times(1)).createMovie(any(MovieRequest.class));
     }

     @Test
     void testUpdateMovie_Success() throws Exception {
         // Arrange
         Long movieId = 1L;
         MovieRequest request = new MovieRequest();
         request.setTitle("Inception");
         request.setReleaseDate(LocalDate.of(2010, 7, 16));
         request.setProductionCompany("Warner Bros");
         request.setRunningTime("148 minutes");
         request.setVersion(MovieVersion._2D); // đảm bảo enum này có
         request.setDirector("Christopher Nolan");
         request.setActors(List.of("Leonardo DiCaprio"));
         request.setGenres(List.of("Action", "Sci-Fi"));
         request.setTrailerUrl("https://example.com/trailer");
         request.setDescription("A mind-bending thriller.");
         request.setAgeRating("PG-13");
         request.setPosterUrl("https://example.com/poster.jpg");
         request.setRating(8.8);
         request.setPurchasePrice(new BigDecimal("1000000.00"));
         request.setPurchaseDate(LocalDate.of(2010, 6, 1));

         ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Movie updated successfully", null);
         when(movieService.updateMovie(eq(movieId), any(MovieRequest.class))).thenReturn(responseObject);

         // Act & Assert
         mockMvc.perform(put("/api/movies/{id}", movieId)
                         .contentType(MediaType.APPLICATION_JSON)
                         .content(objectMapper.writeValueAsString(request)))
                 .andExpect(status().isOk())
                 .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                 .andExpect(jsonPath("$.message").value("Movie updated successfully"));

         verify(movieService, times(1)).updateMovie(eq(movieId), any(MovieRequest.class));
     }

     @Test
     void testDeleteMovie_Success() throws Exception {
         // Arrange
         Long movieId = 1L;
         ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Movie deleted successfully", null);
         when(movieService.deleteMovie(anyLong())).thenReturn(responseObject);

         // Act & Assert
         mockMvc.perform(delete("/api/movies/{id}", movieId))
                 .andExpect(status().isOk())
                 .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                 .andExpect(jsonPath("$.message").value("Movie deleted successfully"));

         verify(movieService, times(1)).deleteMovie(movieId);
     }

     @Test
     void testGetMovies_Success() throws Exception {
         // Arrange
         ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Movies retrieved successfully", null);
         when(movieService.getAllMovies(anyInt(), anyInt())).thenReturn(responseObject);

         // Act & Assert
         mockMvc.perform(get("/api/movies/getAll")
                 .param("page", "0")
                 .param("size", "10"))
                 .andExpect(status().isOk())
                 .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                 .andExpect(jsonPath("$.message").value("Movies retrieved successfully"));

         verify(movieService, times(1)).getAllMovies(0, 10);
     }

     @Test
     void testGetMovieById_Success() throws Exception {
         // Arrange
         Long movieId = 1L;
         ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Movie details retrieved successfully", null);
         when(movieService.getMovieDetailById(anyLong())).thenReturn(responseObject);

         // Act & Assert
         mockMvc.perform(get("/api/movies/detail/{id}", movieId))
                 .andExpect(status().isOk())
                 .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                 .andExpect(jsonPath("$.message").value("Movie details retrieved successfully"));

         verify(movieService, times(1)).getMovieDetailById(movieId);
     }

     @Test
     void testGetUpcomingMovies_Success() throws Exception {
         // Arrange
         ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Upcoming movies retrieved successfully", null);
         when(movieService.getUpcomingMovies(anyInt(), anyInt())).thenReturn(responseObject);

         // Act & Assert
         mockMvc.perform(get("/api/movies/upcomingMovies")
                 .param("page", "0")
                 .param("size", "10"))
                 .andExpect(status().isOk())
                 .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                 .andExpect(jsonPath("$.message").value("Upcoming movies retrieved successfully"));

         verify(movieService, times(1)).getUpcomingMovies(0, 10);
     }

     @Test
     void testGetMoviesWithoutShowtimes_Success() throws Exception {
         // Arrange
         ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Movies without showtimes retrieved successfully", null);
         when(movieService.getMoviesWithoutShowtimes(anyInt(), anyInt())).thenReturn(responseObject);

         // Act & Assert
         mockMvc.perform(get("/api/movies/comingSoon")
                 .param("page", "0")
                 .param("size", "10"))
                 .andExpect(status().isOk())
                 .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                 .andExpect(jsonPath("$.message").value("Movies without showtimes retrieved successfully"));

         verify(movieService, times(1)).getMoviesWithoutShowtimes(0, 10);
     }

     @Test
     void testGetMoviesWithBookingCount_Success() throws Exception {
         // Arrange
         ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Movies with booking count retrieved successfully", null);
         when(movieService.getMoviesWithBookingCount(anyInt(), anyInt())).thenReturn(responseObject);

         // Act & Assert
         mockMvc.perform(get("/api/movies/bookingCounts")
                 .param("page", "0")
                 .param("size", "10"))
                 .andExpect(status().isOk())
                 .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                 .andExpect(jsonPath("$.message").value("Movies with booking count retrieved successfully"));

         verify(movieService, times(1)).getMoviesWithBookingCount(0, 10);
     }

     @Test
     void testGetMoviePageCount_Success() throws Exception {
         // Arrange
         ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Movie page count retrieved successfully", 5);
         when(movieService.getMoviePageCount(anyInt())).thenReturn(responseObject);

         // Act & Assert
         mockMvc.perform(get("/api/movies/page-count")
                 .param("size", "10"))
                 .andExpect(status().isOk())
                 .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                 .andExpect(jsonPath("$.message").value("Movie page count retrieved successfully"))
                 .andExpect(jsonPath("$.data").value(5));

         verify(movieService, times(1)).getMoviePageCount(10);
     }

     @Test
     void testSearchMovies_AnonymousUser_Success() throws Exception {
         // Arrange
         when(authentication.isAuthenticated()).thenReturn(false);
         when(authentication.getPrincipal()).thenReturn("anonymousUser");

         ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Movies search results", null);
         when(movieService.searchMovies(anyString(), anyString(), anyInt(), anyInt(), anySet())).thenReturn(responseObject);

         // Act & Assert
         mockMvc.perform(get("/api/movies/search")
                 .param("keyword", "action")
                 .param("type", "UpComing")
                 .param("page", "0")
                 .param("size", "10"))
                 .andExpect(status().isOk())
                 .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                 .andExpect(jsonPath("$.message").value("Movies search results"));

         verify(movieService, times(1)).searchMovies(eq("action"), eq("UpComing"), eq(0), eq(10),
                 eq(Collections.singleton(PredefinedRole.NOTMEMBER_ROLE)));
     }

     @Test
     void testSearchMovies_AuthenticatedUser_Success() throws Exception {
         // Arrange
         when(authentication.isAuthenticated()).thenReturn(true);
         when(authentication.getPrincipal()).thenReturn("user");

         List<SimpleGrantedAuthority> authorities = new ArrayList<>();
         authorities.add(new SimpleGrantedAuthority("ROLE_MEMBER"));
         doReturn(authorities).when(authentication).getAuthorities();

         ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Movies search results", null);
         when(movieService.searchMovies(anyString(), anyString(), anyInt(), anyInt(), anySet())).thenReturn(responseObject);

         // Act & Assert
         mockMvc.perform(get("/api/movies/search")
                 .param("keyword", "action")
                 .param("type", "UpComing")
                 .param("page", "0")
                 .param("size", "10"))
                 .andExpect(status().isOk())
                 .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                 .andExpect(jsonPath("$.message").value("Movies search results"));

         Set<String> expectedRoles = new HashSet<>();
         expectedRoles.add("ROLE_MEMBER");
         verify(movieService, times(1)).searchMovies(eq("action"), eq("UpComing"), eq(0), eq(10), eq(expectedRoles));
     }

     @Test
     void testGetUpcomingShowDates_Success() throws Exception {
         // Arrange
         Long movieId = 1L;
         ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Upcoming show dates retrieved successfully", null);
         when(showtimeDetailService.getUpcomingShowDates(anyLong())).thenReturn(responseObject);

         // Act & Assert
         mockMvc.perform(get("/api/movies/dates")
                 .param("movieId", movieId.toString()))
                 .andExpect(status().isOk())
                 .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                 .andExpect(jsonPath("$.message").value("Upcoming show dates retrieved successfully"));

         verify(showtimeDetailService, times(1)).getUpcomingShowDates(movieId);
     }

     @Test
     void testGetShowtimesByMovieId_Success() throws Exception {
         // Arrange
         Long movieId = 1L;
         ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Showtimes retrieved successfully", null);
         when(showtimeDetailService.getShowtimeByMovieId(anyLong())).thenReturn(responseObject);

         // Act & Assert
         mockMvc.perform(get("/api/movies/showtimes")
                 .param("movieId", movieId.toString()))
                 .andExpect(status().isOk())
                 .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                 .andExpect(jsonPath("$.message").value("Showtimes retrieved successfully"));

         verify(showtimeDetailService, times(1)).getShowtimeByMovieId(movieId);
     }
 }
