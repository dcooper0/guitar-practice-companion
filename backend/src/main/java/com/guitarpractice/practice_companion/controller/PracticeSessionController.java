package com.guitarpractice.practice_companion.controller;

import com.guitarpractice.practice_companion.model.dto.CreatePracticeSessionDTO;
import com.guitarpractice.practice_companion.model.dto.PracticeSessionDTO;
import com.guitarpractice.practice_companion.service.PracticeSessionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.annotation.RegisteredOAuth2AuthorizedClient;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class PracticeSessionController {

    private final PracticeSessionService practiceSessionService;

    @Autowired
    public PracticeSessionController(PracticeSessionService practiceSessionService) {
        this.practiceSessionService = practiceSessionService;
    }

    @PostMapping("/recordPracticeSession")
    public ResponseEntity<PracticeSessionDTO> recordPracticeSession(@RequestBody @Valid CreatePracticeSessionDTO practiceSessionDTO,
                                                                    @AuthenticationPrincipal OAuth2User principal,
                                                                    @RegisteredOAuth2AuthorizedClient OAuth2AuthorizedClient client){
        String accessToken = client.getAccessToken().getTokenValue();
        PracticeSessionDTO saved = practiceSessionService.recordPracticeSession(accessToken, principal, practiceSessionDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/getPracticeSessions")
    public ResponseEntity<List<PracticeSessionDTO>> findPracticeSessionsBySpotifyUserId(@AuthenticationPrincipal OAuth2User principal){
        List<PracticeSessionDTO> practiceSessions = practiceSessionService.findPracticeSessionsBySpotifyUserId(principal.getAttribute("id"));
        return ResponseEntity.status(HttpStatus.OK).body(practiceSessions);
    }

    @DeleteMapping("/deletePracticeSession/{practiceSessionId}")
    public ResponseEntity<Void> deletePracticeSessionById(@AuthenticationPrincipal OAuth2User principal,
                                                     @PathVariable Long practiceSessionId ){
        practiceSessionService.deletePracticeSessionById(principal, practiceSessionId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/updatePracticeSession/{practiceSessionId}")
    public ResponseEntity<PracticeSessionDTO> updatePracticeSession(@AuthenticationPrincipal OAuth2User principal,
                                                                    @RequestBody Map<String, String> updatedFields,
                                                                    @PathVariable Long practiceSessionId){
        PracticeSessionDTO updated = practiceSessionService.updatePracticeSession(practiceSessionId, updatedFields, principal);
        if (updated == null){
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.status(HttpStatus.OK).body(updated);
    }
}
