package com.group5.movietheater.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Actor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long actorId;

    @Column(nullable = false, length = 100)
    private String actorName;

    @OneToMany(mappedBy = "actor", cascade = CascadeType.ALL)
    private List<MovieActor> movieActors = new ArrayList<>();

    public Actor(String actorName) {
        this.actorName = actorName;
    }
}
