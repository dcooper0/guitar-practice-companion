package com.guitarpractice.practice_companion.model.response;

import java.util.List;

public record SearchTracksResponse(Tracks tracks) {

    public List<SpotifyTrackResponse> getItems() {
        return tracks.items();
    }
    public record Tracks(List<SpotifyTrackResponse> items) {}
}


