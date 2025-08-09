package com.group5.movietheater.serviceimpl;

import java.time.LocalDateTime;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.group5.movietheater.repository.ShowTimeDetailSeatRepository;
import com.group5.movietheater.repository.ShowtimeDetailRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ShowtimeCleanupServiceImpl {
    private final ShowtimeDetailRepository showtimeDetailRepository;
    private final ShowTimeDetailSeatRepository showTimeDetailSeatRepository;

    @Scheduled(cron = "0 0 2 * * ?") // Runs daily at 2 AM
    @Transactional
    public void cleanupExpiredShowtimeDetails() {
        LocalDateTime now = LocalDateTime.now();

        // Find expired showtime details (ended more than 1 day ago)
        showtimeDetailRepository.findByEndTimeBefore(now.minusDays(1)).forEach(showtimeDetail -> {
            // Delete associated seats
            showTimeDetailSeatRepository.deleteByShowtimeDetail(showtimeDetail);

            // Mark as deleted
            showtimeDetail.setDeleted(true);
            showtimeDetailRepository.save(showtimeDetail);
        });
    }
}
