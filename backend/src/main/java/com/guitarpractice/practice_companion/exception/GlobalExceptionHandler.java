package com.guitarpractice.practice_companion.exception;

import com.guitarpractice.practice_companion.model.dto.ApiErrorDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {

    Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(SpotifyApiException.class)
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    public ApiErrorDTO handleSpotifyApiException(SpotifyApiException e, HttpServletRequest request){
        logger.error(e.getMessage());
        return new ApiErrorDTO(
                HttpStatus.BAD_GATEWAY.value(),
                e.getMessage(),
                request.getRequestURI(),
                Instant.now().toString()
        );
    }

    @ExceptionHandler(UnauthorisedActionException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ApiErrorDTO handleUnauthorizedActionException(UnauthorisedActionException e, HttpServletRequest request){
        logger.error(e.getMessage());
        return new ApiErrorDTO(
                HttpStatus.FORBIDDEN.value(),
                e.getMessage(),
                request.getRequestURI(),
                Instant.now().toString()
        );
    }

    @ExceptionHandler(PracticeSessionNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiErrorDTO handlePracticeSessionNotFoundException(PracticeSessionNotFoundException e, HttpServletRequest request){
        logger.error(e.getMessage());
        return new ApiErrorDTO(
                HttpStatus.NOT_FOUND.value(),
                e.getMessage(),
                request.getRequestURI(),
                Instant.now().toString()
        );
    }
}
