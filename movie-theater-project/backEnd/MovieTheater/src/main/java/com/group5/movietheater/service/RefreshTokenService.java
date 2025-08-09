package com.group5.movietheater.service;

import java.util.Optional;

import com.group5.movietheater.entity.RefreshToken;
import com.group5.movietheater.entity.User;

public interface RefreshTokenService {
    Optional<RefreshToken> findByToken(String token);

    RefreshToken createRefreshToken(User user);

    RefreshToken verifyExpiration(RefreshToken token);
}
