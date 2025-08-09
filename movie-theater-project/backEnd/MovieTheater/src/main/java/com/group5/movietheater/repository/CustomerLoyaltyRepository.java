package com.group5.movietheater.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.group5.movietheater.entity.CustomerLoyalty;
import com.group5.movietheater.entity.User;

public interface CustomerLoyaltyRepository extends JpaRepository<CustomerLoyalty, Long> {
    Optional<CustomerLoyalty> findByUserUserId(Long userId);

    Optional<CustomerLoyalty> findByUser(User user);

}
