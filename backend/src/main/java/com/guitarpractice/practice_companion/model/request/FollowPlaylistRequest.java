package com.guitarpractice.practice_companion.model.request;

import com.fasterxml.jackson.annotation.JsonProperty;

public record FollowPlaylistRequest(@JsonProperty("public") boolean isPublic) {
}
