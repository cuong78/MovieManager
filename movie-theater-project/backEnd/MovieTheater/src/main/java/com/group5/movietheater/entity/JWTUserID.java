package com.group5.movietheater.entity;

import jakarta.persistence.*;

import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class JWTUserID {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long jwtUserID;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String token;
}
