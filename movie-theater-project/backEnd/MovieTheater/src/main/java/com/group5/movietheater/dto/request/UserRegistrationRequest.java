package com.group5.movietheater.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.*;

import com.group5.movietheater.enums.Gender;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserRegistrationRequest {
    @NotBlank(message = "Account cannot be blank")
    @Size(min = 6, max = 28, message = "Username must be between 6-28 characters")
    private String username;

    @NotBlank(message = "Password cannot be blank")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    @NotBlank(message = "Confirm Password cannot be blank")
    private String confirmPassword;

    @NotBlank(message = "Full Name cannot be blank")
    private String fullName;

    @NotNull(message = "Date of Birth cannot be null")
    private LocalDate dateOfBirth;

    @NotNull(message = "Sex cannot be blank")
    private Gender gender;

    @NotBlank(message = "Email cannot be blank")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Identity Card cannot be blank")
    @Pattern(regexp = "\\d{9,12}", message = "Identity card must be 9-12 digits")
    private String identityCard;

    @NotBlank(message = "Phone Number cannot be blank")
    @Pattern(regexp = "\\d{10}", message = "Invalid phone number")
    private String phone;

    @NotBlank(message = "Address cannot be blank")
    private String address;
}
