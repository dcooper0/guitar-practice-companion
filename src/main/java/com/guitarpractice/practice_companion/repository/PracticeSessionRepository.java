package com.guitarpractice.practice_companion.repository;

import com.guitarpractice.practice_companion.entity.PracticeSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PracticeSessionRepository extends JpaRepository<PracticeSession, Long> {
    List<PracticeSession> findBySpotifyUser_spotifyUserIdOrderByDateDesc(String spotifyUserId);
}
