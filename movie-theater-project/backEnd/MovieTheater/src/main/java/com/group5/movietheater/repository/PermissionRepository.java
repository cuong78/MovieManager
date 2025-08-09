package com.group5.movietheater.repository;

import java.util.Optional;
import java.util.Set;

import jakarta.validation.constraints.NotBlank;

import org.springframework.data.jpa.repository.JpaRepository;

import com.group5.movietheater.entity.Permission;

public interface PermissionRepository extends JpaRepository<Permission, String> {
    Set<Permission> findByNameIn(Set<String> names);

    Optional<Object> findByName(String userRead);

    boolean existsByName(@NotBlank(message = "Permission name is required") String name);

    boolean existsByCode(String code);
}
