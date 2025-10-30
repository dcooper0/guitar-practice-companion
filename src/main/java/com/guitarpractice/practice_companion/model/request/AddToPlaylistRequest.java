package com.guitarpractice.practice_companion.model.request;

import java.util.List;

public record AddToPlaylistRequest(List<String> uris) {
    public static AddToPlaylistRequest addToPlaylistBySpotifyId(String spotifyTrackId){
        return new AddToPlaylistRequest(List.of("spotify:track:" + spotifyTrackId));
    }
}