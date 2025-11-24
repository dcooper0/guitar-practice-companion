package com.guitarpractice.practice_companion.controller;

import com.guitarpractice.practice_companion.model.response.AddToPlaylistResponse;
import com.guitarpractice.practice_companion.model.response.PlaylistResponse;
import com.guitarpractice.practice_companion.model.response.SpotifyTrackResponse;
import com.guitarpractice.practice_companion.service.SpotifyService;
import com.guitarpractice.practice_companion.service.UserService;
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
public class SpotifyController {

    private final UserService userService;
    private final SpotifyService spotifyService;

    public SpotifyController(UserService userService, SpotifyService spotifyService) {
        this.userService = userService;
        this.spotifyService = spotifyService;
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String,Object>> getCurrentUser(@RegisteredOAuth2AuthorizedClient OAuth2AuthorizedClient client,
                                                             @AuthenticationPrincipal OAuth2User principal){
        userService.saveUserToDatabase(principal);
        Map<String, Object> userAttributes = principal.getAttributes();
        return ResponseEntity.status(HttpStatus.OK).body(userAttributes);
    }

    @GetMapping("/getUsersPracticePlaylist")
    public ResponseEntity<PlaylistResponse> getUsersPracticePlaylist(@RegisteredOAuth2AuthorizedClient OAuth2AuthorizedClient authorizedClient,
                                                     @AuthenticationPrincipal OAuth2User principal){
        String accessToken = authorizedClient.getAccessToken().getTokenValue();
        PlaylistResponse playlist = spotifyService.getUsersPracticePlaylist(accessToken, principal);
        return ResponseEntity.status(HttpStatus.OK).body(playlist);
    }

    @GetMapping("/track/{trackId}")
    public ResponseEntity<SpotifyTrackResponse> getTrack(
            @PathVariable String trackId,
            @RegisteredOAuth2AuthorizedClient("spotify") OAuth2AuthorizedClient authorizedClient) {
        String accessToken = authorizedClient.getAccessToken().getTokenValue();
        SpotifyTrackResponse track = spotifyService.getTrack(trackId, accessToken);
        return ResponseEntity.status(HttpStatus.OK).body(track);
    }

    @PostMapping("/searchForTracks")
    public ResponseEntity<List<SpotifyTrackResponse>> searchForTrack(@RequestParam String artist,
                                                        @RequestParam String song,
                                                        @RegisteredOAuth2AuthorizedClient OAuth2AuthorizedClient client){
        String accessToken = client.getAccessToken().getTokenValue();
        List<SpotifyTrackResponse> results = spotifyService.searchForTracks(accessToken, artist, song);
        return ResponseEntity.status(HttpStatus.OK).body(results);
    }

    @PostMapping("/addTrackToPlaylist")
    public ResponseEntity<AddToPlaylistResponse> addTrackToPlaylist(@RegisteredOAuth2AuthorizedClient OAuth2AuthorizedClient client,
                                                    @RequestParam String spotifyTrackId,
                                                    @AuthenticationPrincipal OAuth2User principal){
        String accessToken = client.getAccessToken().getTokenValue();
        AddToPlaylistResponse response = spotifyService.addTrackToPlaylist(accessToken,spotifyTrackId, principal);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

}
