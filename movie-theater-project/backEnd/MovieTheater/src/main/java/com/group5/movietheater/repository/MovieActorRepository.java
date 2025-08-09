package com.group5.movietheater.repository;

import jakarta.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.group5.movietheater.entity.Movie;
import com.group5.movietheater.entity.MovieActor;

@Repository
public interface MovieActorRepository extends JpaRepository<MovieActor, Long> {
    @Modifying
    @Transactional
    @Query("DELETE FROM MovieActor ma WHERE ma.movie = :movie")
    void deleteByMovie(Movie movie);

}
