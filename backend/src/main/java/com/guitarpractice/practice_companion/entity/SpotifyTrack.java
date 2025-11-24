package com.guitarpractice.practice_companion.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@Entity
@Table(name = "spotify_tracks")
public class SpotifyTrack {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "spotify_id", nullable = false)
    private String spotifyId;

    @Column(name = "track_name", nullable = false)
    private String trackName;

    @Column(nullable = false)
    private String artist;

    public SpotifyTrack(String spotifyTrackId, String name, String artist) {
        this.spotifyId = spotifyTrackId;
        this.trackName = name;
        this.artist = artist;
    }
}
