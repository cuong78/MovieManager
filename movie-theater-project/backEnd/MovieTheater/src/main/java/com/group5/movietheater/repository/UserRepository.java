package com.group5.movietheater.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.group5.movietheater.entity.Role;
import com.group5.movietheater.entity.User;
import com.group5.movietheater.enums.UserStatus;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByEmailAndUserIdNot(String email, Long userId);

    @Query("SELECT u.userId FROM User u WHERE u.email = :email")
    Long findUserIdByEmail(@Param("email") String email);

    Optional<User> findByPhone(String phone);

    boolean existsByPhone(String phone);

    boolean existsByPhoneAndUserIdNot(String phone, Long userId);

    boolean existsByIdentityCard(String identityCard);

    boolean existsByIdentityCardAndUserIdNot(String identityCard, Long userId);

    Page<User> findByRolesContainingAndStatus(Role employeeRole, UserStatus userStatus, Pageable pageable);

    long countByRolesContaining(Role employeeRole);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.customerLoyalty WHERE u.userId = :userId")
    Optional<User> findWithCustomerLoyaltyById(@Param("userId") Long userId);

    @Query("SELECT u FROM User u WHERE u.email = :identifier OR u.phone = :identifier")
    Optional<User> findByEmailOrPhone(String identifier, String identifier2);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.customerLoyalty WHERE LOWER(u.email) = LOWER(:email)")
    Optional<User> findWithCustomerLoyaltyByEmail(String email);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.customerLoyalty WHERE u.phone = :phone")
    Optional<User> findWithCustomerLoyaltyByPhone(String phone);

    List<User> findByRoles_Name(String memberRole);
}
