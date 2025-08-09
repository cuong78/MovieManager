package com.group5.movietheater.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

import com.group5.movietheater.enums.ActivityType;

import lombok.*;

@Entity
@Table(name = "user_activity_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserActivityLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ActivityType activityType;

    @Column(nullable = true)
    private Long userId;

    @Column
    private Long editorId;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(length = 500)
    private String details;
}
