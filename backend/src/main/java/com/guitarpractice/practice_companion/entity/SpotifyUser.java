package com.guitarpractice.practice_companion.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "spotify_users")
public class SpotifyUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "spotify_display_name",nullable = false, unique = true)
    private String displayName;

    @Column(name = "spotify_user_id",nullable = false, unique = true)
    private String spotifyUserId;

    @Column(unique = true)
    private String email;

    @Column(nullable = false)
    private String role = "ROLE_USER";

    @Column(name = "practice_playlist_id", nullable = false)
    private String practicePlaylistId;

    @OneToMany(mappedBy = "spotifyUser", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<PracticeSession> practiceSessions = new ArrayList<>();
}
