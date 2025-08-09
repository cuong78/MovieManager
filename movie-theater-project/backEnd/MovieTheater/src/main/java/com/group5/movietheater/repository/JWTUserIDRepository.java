package com.group5.movietheater.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.group5.movietheater.entity.JWTUserID;

@Repository
public interface JWTUserIDRepository extends JpaRepository<JWTUserID, Long> {}
