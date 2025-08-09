package com.group5.movietheater.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.group5.movietheater.entity.Movie;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {

    @Query("SELECT m FROM Movie m WHERE m.deleted = false")
    Page<Movie> findAll(Pageable pageable);

    @Query(
            """
	SELECT m FROM Movie m
	WHERE m.deleted = false
	AND NOT EXISTS (
		SELECT 1 FROM Showtime s
		WHERE s.movie = m
	)
""")
    Page<Movie> findMoviesWithoutAnyShowtimes(Pageable pageable);

    Optional<Movie> findByMovieIdAndDeletedIsFalse(Long id);

    @Query(
            """
	SELECT DISTINCT m FROM Movie m
	LEFT JOIN m.movieActors ma
	LEFT JOIN ma.actor a
	LEFT JOIN m.movieGenres mg
	LEFT JOIN mg.genre g
	WHERE m.deleted = false AND (
		LOWER(m.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
		OR LOWER(a.actorName) LIKE LOWER(CONCAT('%', :keyword, '%'))
		OR LOWER(g.genre) LIKE LOWER(CONCAT('%', :keyword, '%'))
	)
""")
    Page<Movie> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
}
