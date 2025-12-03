package com.guitarpractice.practice_companion;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.guitarpractice.practice_companion.controller.PracticeSessionController;
import com.guitarpractice.practice_companion.exception.SpotifyApiException;
import com.guitarpractice.practice_companion.exception.UnauthorisedActionException;
import com.guitarpractice.practice_companion.model.dto.CreatePracticeSessionDTO;
import com.guitarpractice.practice_companion.model.dto.PracticeSessionDTO;
import com.guitarpractice.practice_companion.service.PracticeSessionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PracticeSessionController.class)
public class GlobalExceptionHandlerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    PracticeSessionService practiceSessionService;

    @Test
    void unauthorisedActionException_returns_403() throws Exception {
        doThrow(new UnauthorisedActionException("Cannot delete other user's practice session."))
                .when(practiceSessionService).deletePracticeSessionById(any(), anyLong());

        mvc.perform(delete("/api/deletePracticeSession/{id}", 1L)
                        .with(oauth2Login())
                        .with(oauth2Client("spotify"))
                        .with(csrf()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Cannot delete other user's practice session."))
                .andExpect(jsonPath("$.path").value("/api/deletePracticeSession/1"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void spotifyApiException_returns_502() throws Exception {
        when(practiceSessionService.recordPracticeSession(anyString(), any(), any()))
                .thenThrow(new SpotifyApiException("Spotify API error"));

        CreatePracticeSessionDTO mockRequest = new CreatePracticeSessionDTO(
                "123", "2025-12-03", "notes", 5, 5);

        mvc.perform(post("/api/recordPracticeSession")
                        .with(oauth2Login())
                        .with(oauth2Client("spotify"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(mockRequest)))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.status").value(502))
                .andExpect(jsonPath("$.error").value("Spotify API error"))
                .andExpect(jsonPath("$.path").value("/api/recordPracticeSession"))
                .andExpect(jsonPath("$.timestamp").exists());
    }
}
