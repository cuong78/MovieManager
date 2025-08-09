package com.group5.movietheater.service;

import com.group5.movietheater.entity.User;

public interface TokenService {
    String generateToken(User user);

    User getAccountByToken(String token);

}
