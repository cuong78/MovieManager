package com.group5.movietheater.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeResponse {
    private Long userId;
    private String fullName;
    private String identityCard;
    private String email;
    private String phoneNumber;
    private String address;
}
