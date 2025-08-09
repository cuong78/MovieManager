package com.group5.movietheater.repository;

import java.util.Collection;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.group5.movietheater.entity.ShowtimeDetail;
import com.group5.movietheater.entity.Ticket;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    Collection<Object> findByShowtimeDetail(ShowtimeDetail showtimeDetail);
}
