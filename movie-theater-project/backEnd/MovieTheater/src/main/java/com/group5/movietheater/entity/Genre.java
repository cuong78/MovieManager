package com.group5.movietheater.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Genre {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long genreId;

    @Column(nullable = false, length = 50, unique = true)
    private String genre;

    @OneToMany(mappedBy = "genre", cascade = CascadeType.ALL)
    private List<MovieGenre> movieGenres = new ArrayList<>();

    public Genre(String genreName) {
        this.genre = genreName;
    }
}
