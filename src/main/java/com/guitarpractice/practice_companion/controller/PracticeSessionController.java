package com.guitarpractice.practice_companion.controller;

import com.guitarpractice.practice_companion.entity.PracticeSession;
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

@RestController
@RequestMapping("/api")
public class PracticeSessionController {

    private final PracticeSessionService practiceSessionService;

    @Autowired
    public PracticeSessionController(PracticeSessionService practiceSessionService) {
        this.practiceSessionService = practiceSessionService;
    }

    @PostMapping("/recordPracticeSession")
    public ResponseEntity<PracticeSession> recordPracticeSession(@RequestBody @Valid PracticeSession practiceSession,
                                                                 @AuthenticationPrincipal OAuth2User principal,
                                                                 @RegisteredOAuth2AuthorizedClient OAuth2AuthorizedClient client){
        String accessToken = client.getAccessToken().getTokenValue();
        PracticeSession saved = practiceSessionService.recordPracticeSession(accessToken, principal, practiceSession);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/getPracticeSessions")
    public ResponseEntity<List<PracticeSession>> findPracticeSessionsBySpotifyUserId(@AuthenticationPrincipal OAuth2User principal){
        List<PracticeSession> practiceSessions = practiceSessionService.findPracticeSessionsBySpotifyUserId(principal.getAttribute("id"));
        return ResponseEntity.status(HttpStatus.OK).body(practiceSessions);
    }

    @DeleteMapping("/deletePracticeSession/{practiceSessionId}")
    public ResponseEntity<Void> deletePracticeSessionById(@AuthenticationPrincipal OAuth2User principal,
                                                     @PathVariable Long practiceSessionId ){
        practiceSessionService.deletePracticeSessionById(principal, practiceSessionId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/updatePracticeSession")
    public ResponseEntity<PracticeSession> updatePracticeSession(@AuthenticationPrincipal OAuth2User principal,
                                                                 @RequestBody PracticeSession practiceSession){
        PracticeSession updated = practiceSessionService.updatePracticeSession(practiceSession, principal);
        return ResponseEntity.status(HttpStatus.OK).body(updated);
    }
}
