package com.group5.movietheater.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.group5.movietheater.entity.VerificationToken;

public interface VerificationTokenRepository extends JpaRepository<VerificationToken, Long> {
    VerificationToken findByToken(String token);

}
