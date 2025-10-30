package com.guitarpractice.practice_companion.exception;

public class SpotifyTrackNotFoundException extends RuntimeException {
    public SpotifyTrackNotFoundException(String message) {
        super(message);
    }
}
