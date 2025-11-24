package com.guitarpractice.practice_companion.model.response;

import java.util.List;

public record SpotifyTrackResponse(
        String id,
        String name,
        int duration_ms,
        AlbumSummary album,
        List<ArtistSummary> artists
) {
    public record AlbumSummary(String name, String id) {}
    public record ArtistSummary(String name, String id) {}
}