package com.guitarpractice.practice_companion.model.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreatePracticeSessionDTO(@NotBlank String spotifyTrackId,
                                       @NotBlank String date,
                                       @NotBlank String notes,
                                       @Min(1) int durationMinutes,
                                       @Min(1) @Max(10) int difficulty ) {
}
