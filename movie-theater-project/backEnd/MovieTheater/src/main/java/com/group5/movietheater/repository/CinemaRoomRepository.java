package com.group5.movietheater.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.group5.movietheater.entity.CinemaRoom;

@Repository
public interface CinemaRoomRepository extends JpaRepository<CinemaRoom, Long> {
    Optional<CinemaRoom> findByRoomName(String roomName);

    Optional<CinemaRoom> findByCinemaRoomIdAndDeletedFalse(Long id);

}
