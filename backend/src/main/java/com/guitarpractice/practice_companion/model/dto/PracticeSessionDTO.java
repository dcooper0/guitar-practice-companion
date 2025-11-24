package com.guitarpractice.practice_companion.model.dto;

public record PracticeSessionDTO(
        Long id,
        String date,
        int durationMinutes,
        int difficulty,
        String notes,
        Track track
) {
    public record Track(String spotifyId, String name, String artist){}
}