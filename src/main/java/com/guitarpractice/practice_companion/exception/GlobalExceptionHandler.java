package com.guitarpractice.practice_companion.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.client.HttpClientErrorException;

import java.time.format.DateTimeParseException;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String,String>> handle(RuntimeException e) {
        logger.warn("Unhandled runtime exception: {}", e.getMessage());
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleHttpMessageNotReadable(HttpMessageNotReadableException e) {
        logger.error("Malformed JSON or type mismatch: {}", e.getMessage());
        return ResponseEntity.badRequest().body(Map.of("error", "Malformed JSON or invalid field type"));
    }

    @ExceptionHandler(DateTimeParseException.class)
    public ResponseEntity<Map<String,String>> handleDateTimeParseException(DateTimeParseException e) {
        logger.error("Invalid date format: {}", e.getParsedString());
        return ResponseEntity.badRequest().body(Map.of("error", "Invalid date format. Expected yyyy-MM-dd"));
    }

    @ExceptionHandler(HttpClientErrorException.class)
    public ResponseEntity<Map<String,String>> handleHttpClientErrorException(HttpClientErrorException e){
        int status = e.getStatusCode().value();
        String message = switch (status){
            case 400 -> "Spotify API: Bad request - check your query parameters.";
            case 401 -> "Spotify API: Unauthorized - access token expired or invalid.";
            case 403 -> "Spotify API: Forbidden - insufficient permissions.";
            case 404 -> "Spotify API: Resource not found.";
            case 429 -> "Spotify API: Rate limit exceeded.";
            default -> "Spotify API error " + status;
        };
        logger.warn("Handled Spotify API error [{}]", status);
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(Map.of("error", message));
    }

    @ExceptionHandler(SpotifyTrackNotFoundException.class)
    public ResponseEntity<Map<String,String>> handleSpotifyTrackNotFoundException(SpotifyTrackNotFoundException e){
        logger.error(e.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
    }

    @ExceptionHandler(SpotifyApiException.class)
    public ResponseEntity<Map<String,String>> handleSpotifyApiException(SpotifyApiException e){
        logger.error(e.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(Map.of("error", e.getMessage()));
    }

}
