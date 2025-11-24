package com.guitarpractice.practice_companion.model.dto;

public record ApiErrorDTO(
        int status,
        String error,
        String path,
        String timestamp
) {}