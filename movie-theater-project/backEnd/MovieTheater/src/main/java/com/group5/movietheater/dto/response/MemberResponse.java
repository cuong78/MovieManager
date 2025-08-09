package com.group5.movietheater.dto.response;

import java.time.LocalDate;
import java.util.Set;

import com.group5.movietheater.enums.UserStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemberResponse {
    private Long userId;
    private String username;
    private String email;
    private String identity_Card;
    private String fullName;
    private String phone;
    private String address;
    private LocalDate dateOfBirth;
    private UserStatus status;
    private Set<String> roles;
}
