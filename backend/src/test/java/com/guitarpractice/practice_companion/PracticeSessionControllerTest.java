package com.guitarpractice.practice_companion;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.guitarpractice.practice_companion.controller.PracticeSessionController;
import com.guitarpractice.practice_companion.exception.PracticeSessionNotFoundException;
import com.guitarpractice.practice_companion.model.dto.CreatePracticeSessionDTO;
import com.guitarpractice.practice_companion.model.dto.PracticeSessionDTO;
import com.guitarpractice.practice_companion.service.PracticeSessionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.reactive.TransactionalOperatorExtensionsKt;

import javax.print.attribute.standard.Media;
import java.util.List;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PracticeSessionController.class)
public class PracticeSessionControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    PracticeSessionService practiceSessionService;

    @Test
    void recordPracticeSession_saves_session() throws Exception{
        CreatePracticeSessionDTO mockRequest = new CreatePracticeSessionDTO("123", "2025-12-01",
                "Test notes", 10, 10);
                new PracticeSessionDTO.Track("123", "Test Song", "Test Artist");
       PracticeSessionDTO mockResponse = new PracticeSessionDTO(1L, "2025-12-01",
                10, 10, "Test notes", null);
        when(practiceSessionService.recordPracticeSession(anyString(), any(), any())).thenReturn(mockResponse);
        mvc.perform(post("/api/recordPracticeSession")
                .with(oauth2Login().authorities(new SimpleGrantedAuthority("ROLE_USER")))
                .with(oauth2Client("spotify"))
                .with(csrf())
                .content(new ObjectMapper().writeValueAsString(mockRequest))
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated());
    }

    @Test
    void updatePracticeSession_updates_successfully() throws Exception{
        PracticeSessionDTO mockSession = new PracticeSessionDTO(1L, "2025-12-01", 10, 10,
                "test notes", new PracticeSessionDTO.Track(
                "123", "Test Song", "Test Artist"));
        when(practiceSessionService.updatePracticeSession(any(), any(), any())).thenReturn(mockSession);
        mvc.perform(patch("/api/updatePracticeSession/{practiceSessionId}", 1)
                .with(oauth2Login().authorities(new SimpleGrantedAuthority("ROLE_USER")))
                .with(oauth2Client("spotify"))
                .with(csrf())
                .content(new ObjectMapper().writeValueAsString(mockSession))
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }


    @Test
    void updatePracticeSession_session_not_found() throws Exception{
        PracticeSessionDTO mockSession = new PracticeSessionDTO(1L, "2025-12-01", 10, 10,
                "test notes", new PracticeSessionDTO.Track(
                "123", "Test Song", "Test Artist"));
        when(practiceSessionService.updatePracticeSession
                (any(), any(), any())).thenThrow(new PracticeSessionNotFoundException("Session not found"));
        mvc.perform(patch("/api/updatePracticeSession/{practiceSessionId}", 1)
                        .with(oauth2Login().authorities(new SimpleGrantedAuthority("ROLE_USER")))
                        .with(oauth2Client("spotify"))
                        .with(csrf())
                        .content(new ObjectMapper().writeValueAsString(mockSession))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
}
