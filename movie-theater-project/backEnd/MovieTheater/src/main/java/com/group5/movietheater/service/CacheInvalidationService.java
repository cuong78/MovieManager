package com.group5.movietheater.service;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.group5.movietheater.event.ShowtimeModifiedEvent;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class CacheInvalidationService {

    private static final String CACHE_SHOWTIMES_MOVIE = "showtimes:movie";
    private static final String CACHE_SHOWTIMES_DATES = "showtimes:dates";
    private static final String CACHE_SHOWTIMES_DETAILS = "showtimes:details";
    
 
    @EventListener
    @CacheEvict(value = {CACHE_SHOWTIMES_MOVIE, CACHE_SHOWTIMES_DATES, CACHE_SHOWTIMES_DETAILS}, allEntries = true)
    public void handleShowtimeModified(ShowtimeModifiedEvent event) {
        if (log.isInfoEnabled()) {
            log.info("Invalidating showtime cache due to {} for movieId: {}, showtimeDetailId: {}", 
                event.getAction(), event.getMovieId(), event.getShowtimeDetailId());
        }
    }

}
