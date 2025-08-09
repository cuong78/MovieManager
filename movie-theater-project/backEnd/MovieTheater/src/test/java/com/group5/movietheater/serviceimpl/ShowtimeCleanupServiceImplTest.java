package com.group5.movietheater.serviceimpl;

import com.group5.movietheater.entity.ShowtimeDetail;
import com.group5.movietheater.repository.ShowTimeDetailSeatRepository;
import com.group5.movietheater.repository.ShowtimeDetailRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShowtimeCleanupServiceImplTest {

    @Mock
    private ShowtimeDetailRepository showtimeDetailRepository;

    @Mock
    private ShowTimeDetailSeatRepository showTimeDetailSeatRepository;

    @InjectMocks
    private ShowtimeCleanupServiceImpl cleanupService;

    private ShowtimeDetail expiredShowtime;

    @BeforeEach
    void setUp() {
        expiredShowtime = ShowtimeDetail.builder()
                .showtimeDetailId(1L)
                .endTime(LocalDateTime.now().minusDays(2))
                .deleted(false)
                .build();
    }

    @Test
    void cleanupExpiredShowtimeDetails_shouldDeleteSeatsAndMarkShowtimeAsDeleted() {
        // Arrange
        when(showtimeDetailRepository.findByEndTimeBefore(any(LocalDateTime.class)))
                .thenReturn(List.of(expiredShowtime));

        // Act
        cleanupService.cleanupExpiredShowtimeDetails();

        // Assert
        verify(showTimeDetailSeatRepository, times(1)).deleteByShowtimeDetail(expiredShowtime);
        verify(showtimeDetailRepository, times(1)).save(argThat(sd -> sd.isDeleted()));
    }

    @Test
    void cleanupExpiredShowtimeDetails_shouldDoNothingIfNoExpiredShowtimes() {
        // Arrange
        when(showtimeDetailRepository.findByEndTimeBefore(any(LocalDateTime.class)))
                .thenReturn(List.of());

        // Act
        cleanupService.cleanupExpiredShowtimeDetails();

        // Assert
        verify(showTimeDetailSeatRepository, never()).deleteByShowtimeDetail(any());
        verify(showtimeDetailRepository, never()).save(any());
    }
}
