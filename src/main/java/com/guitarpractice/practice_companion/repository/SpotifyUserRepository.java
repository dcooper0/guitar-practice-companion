package com.guitarpractice.practice_companion.repository;

import com.guitarpractice.practice_companion.entity.SpotifyUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SpotifyUserRepository extends JpaRepository<SpotifyUser, Long> {

    SpotifyUser findBySpotifyUserId(String spotifyUserId);


    SpotifyUser findByDisplayName(String displayName);
}
