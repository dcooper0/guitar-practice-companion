package com.guitarpractice.practice_companion.model.request;

import com.fasterxml.jackson.annotation.JsonProperty;

public record CreatePlaylistRequest(String name, String description, @JsonProperty("public") boolean isPublic) {}

