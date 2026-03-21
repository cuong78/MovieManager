package com.group5.movietheater.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

import com.group5.movietheater.enums.MovieVersion;

import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Movie {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long movieId;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false)
    private LocalDate releaseDate;

    @Column(nullable = false, length = 100)
    private String productionCompany;

    @Column(nullable = false)
    private String runningTime;

    @Enumerated(EnumType.STRING)
    @Column(length = 3)
    private MovieVersion version;

    @Column(nullable = false, length = 50)
    private String director;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String trailerUrl;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, length = 5)
    private String ageRating;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String posterUrl;

    @Column(nullable = false)
    private Double rating;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal purchasePrice;

    @Column
    private LocalDate purchaseDate;

    @Column(nullable = false)
    private boolean checkDeleteShowtime = false;

    @Column(nullable = false)
    private boolean trending = false;

    // Updated relationships
    @OneToMany(mappedBy = "movie", cascade = CascadeType.ALL)
    private List<MovieGenre> movieGenres = new ArrayList<>();

    @OneToMany(mappedBy = "movie", cascade = CascadeType.ALL)
    private List<MovieActor> movieActors = new ArrayList<>();

    @OneToMany(mappedBy = "movie", cascade = CascadeType.ALL)
    private List<Showtime> showtimes = new ArrayList<>();

    @Column(nullable = false)
    private boolean deleted = false;
}
