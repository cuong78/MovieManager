package com.group5.movietheater.dto.request;

import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserRequest {
    public String username;
    public String email;
    public String password;
    public String fullname;
    public String phone;
    public String address;
    public LocalDate dateOfBirth;
    public String identity_Card;
}
