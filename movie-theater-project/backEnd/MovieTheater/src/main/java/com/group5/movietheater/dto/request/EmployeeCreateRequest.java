package com.group5.movietheater.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.*;

import com.group5.movietheater.enums.Gender;

import lombok.*;

@Getter
@Setter
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeCreateRequest {
    @NotBlank(message = "Username is mandatory")
    @Size(max = 28, message = "Username max length is 28")
    private String username;

    @NotBlank(message = "Password is mandatory")
    @Size(max = 28, message = "Password max length is 28")
    private String password;

    @NotBlank(message = "Confirm password is mandatory")
    @Size(max = 28, message = "Confirm password max length is 28")
    private String confirmPassword;

    @NotBlank(message = "Full name is mandatory")
    @Size(max = 100, message = "Full name max length is 100")
    private String fullName;

    @NotBlank(message = "Email is mandatory")
    @Email(message = "Invalid email format")
    @Size(max = 255, message = "Email max length is 255")
    private String email;

    @NotBlank(message = "Phone is mandatory")
    @Size(min = 9, max = 15, message = "Phone number must be between 9 and 15 characters")
    @Pattern(regexp = "^\\+?[0-9]*$", message = "Phone number is invalid")
    private String phone;

    @NotBlank(message = "Address is mandatory")
    @Size(max = 255, message = "Address max length is 255")
    private String address;

    @NotBlank(message = "Identity card is mandatory")
    @Size(max = 255, message = "Identity card max length is 255")
    private String identityCard;

    @NotNull(message = "Date of birth is mandatory")
    private LocalDate dateOfBirth;

    @NotNull(message = "Gender is mandatory")
    private Gender gender;
}
