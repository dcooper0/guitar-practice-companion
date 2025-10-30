package com.guitarpractice.practice_companion.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Setter
@Getter
@NoArgsConstructor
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
    @NotNull
    private String spotifyTrackId;

    @Column(nullable = false)
    @NotNull
    private String artist;

    @Column(name="track_name", nullable = false)
    @NotNull
    private String trackName;

    @Column(nullable = false)
    @NotNull
    private LocalDate date;

    @Column(name = "duration_minutes", nullable = false)
    @NotNull
    private Integer durationMinutes;

    @NotNull
    @Column(nullable = false)
    private String notes;

    @NotNull
    @Column(nullable = false)
    @Min(1)
    @Max(10)
    private Integer difficulty;
}