package com.group5.movietheater.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.group5.movietheater.entity.Role;

public interface RoleRepository extends JpaRepository<Role, String> {
    Optional<Role> findByName(String name);

    boolean existsByName(String name);
}
