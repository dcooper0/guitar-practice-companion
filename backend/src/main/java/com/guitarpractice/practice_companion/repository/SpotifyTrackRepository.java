package com.guitarpractice.practice_companion.repository;

import com.guitarpractice.practice_companion.entity.SpotifyTrack;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SpotifyTrackRepository extends JpaRepository<SpotifyTrack, Long> {

    SpotifyTrack findBySpotifyId(String spotifyId);

    boolean existsBySpotifyId(String spotifyTrackId);
}
