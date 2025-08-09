package com.group5.movietheater.repository;

import jakarta.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.group5.movietheater.entity.Movie;
import com.group5.movietheater.entity.MovieGenre;

@Repository
public interface MovieGenreRepository extends JpaRepository<MovieGenre, Long> {
    @Modifying
    @Transactional
    @Query("DELETE FROM MovieGenre mg WHERE mg.movie = :movie")
    void deleteByMovie(Movie movie);

}
