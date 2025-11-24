package com.guitarpractice.practice_companion.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "practice_sessions")
public class PracticeSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonBackReference
    private SpotifyUser spotifyUser;

    @Column(name = "spotify_track_id", nullable = false)
    private String spotifyTrackId;

    @Column(nullable = false)
    private String artist;

    @Column(name="track_name", nullable = false)
    private String trackName;

    @Column(nullable = false)
    private LocalDate date;

    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes;

    @Column(nullable = false)
    private String notes;

    @Column(nullable = false)
    private Integer difficulty;

    public PracticeSession(SpotifyUser spotifyUser, String spotifyTrackId, String artist, String trackName, LocalDate date, Integer durationMinutes, String notes, Integer difficulty) {
        this.spotifyUser = spotifyUser;
        this.spotifyTrackId = spotifyTrackId;
        this.artist = artist;
        this.trackName = trackName;
        this.date = date;
        this.durationMinutes = durationMinutes;
        this.notes = notes;
        this.difficulty = difficulty;
    }

}