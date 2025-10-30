package com.guitarpractice.practice_companion.model.response;

import java.util.List;

public record PlaylistResponse(
        String id,
        String name,
        Owner owner,
        Tracks tracks
) {
    public record Owner(String display_name) {}

    public record Tracks(List<Item> items) {}

    public record Item(Track track) {}

    public record Track(
            String id,
            String name,
            List<Artist> artists
    ) {}

    public record Artist(String name) {}
}