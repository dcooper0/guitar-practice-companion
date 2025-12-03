package com.guitarpractice.practice_companion;

import com.guitarpractice.practice_companion.controller.SpotifyController;
import com.guitarpractice.practice_companion.model.response.AddToPlaylistResponse;
import com.guitarpractice.practice_companion.model.response.PlaylistResponse;
import com.guitarpractice.practice_companion.model.response.SpotifyTrackResponse;
import com.guitarpractice.practice_companion.service.SpotifyService;
import com.guitarpractice.practice_companion.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SpotifyController.class)
class SpotifyControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private SpotifyService spotifyService;

    @MockitoBean
    private UserService userService;

    @Test
    void getTrack_when_authenticated_returns_track() throws Exception{
        SpotifyTrackResponse mockResponse = new SpotifyTrackResponse("123", "Test Song", 1, null, null);
        when(spotifyService.getTrack(eq("123"), anyString())).thenReturn(mockResponse);
        mvc.perform(get("/api/track/{trackId}", "123")
                .with(oauth2Login().authorities(new SimpleGrantedAuthority("ROLE_USER")))
                .with(oauth2Client("spotify")))
                .andExpect(jsonPath("$.id").value("123"))
                .andExpect(jsonPath("$.name").value("Test Song"))
                .andExpect(status().isOk());
    }

    @Test
    void searchForTrack_returns_list_of_resuls() throws Exception{
        List<SpotifyTrackResponse> mockResults = new ArrayList<>(List.of(
                new SpotifyTrackResponse("123", "Test Song", 1, null, null)
        ));
        when(spotifyService.searchForTracks(anyString(), anyString(), anyString())).thenReturn(mockResults);
        mvc.perform(post("/api/searchForTracks")
                .with(oauth2Login().authorities(new SimpleGrantedAuthority("ROLE_USER")))
                .with(oauth2Client("spotify"))
                .with(csrf())
                .param("artist", "Artist01")
                .param("song", "Song01"))
                .andExpect(status().isOk());
    }

    @Test
    void getCurrentUser_gets_and_returns_current_user() throws Exception{
        mvc.perform(get("/api/me")
                        .with(oauth2Login()
                                .authorities(new SimpleGrantedAuthority("ROLE_USER"))
                                .attributes(attrs -> attrs.put("id", "123"))
                        )
                        .with(oauth2Client("spotify")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("123"));
    }

    @Test
    void getUsersPracticePlaylist_returns_playlist() throws Exception{
        PlaylistResponse mockResponse = new PlaylistResponse("123", "Test Playlist",
                new PlaylistResponse.Owner("dcooper0"), new PlaylistResponse.Tracks(List.of(
                        new PlaylistResponse.Item(
                        new PlaylistResponse.Track("123", "Test Track", null))
        )));
        when(spotifyService.getUsersPracticePlaylist(anyString(), any())).thenReturn(mockResponse);
        mvc.perform(get("/api/getUsersPracticePlaylist")
                .with(oauth2Login().authorities(new SimpleGrantedAuthority("ROLE_USER")))
                .with(oauth2Client("spotify")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("123"))
                .andExpect(jsonPath("$.name").value("Test Playlist"))
                .andExpect(jsonPath("$.owner.display_name").value("dcooper0"))
                .andExpect(jsonPath("$.tracks.items[0].track.id").value("123"))
                .andExpect(jsonPath("$.tracks.items[0].track.name").value("Test Track"));

    }

    @Test
    void addTrackToPlaylist_adds_track() throws Exception {
        AddToPlaylistResponse mockResponse = new AddToPlaylistResponse("snapshot-001");
        when(spotifyService.addTrackToPlaylist(anyString(), anyString(), any())).thenReturn(mockResponse);
        mvc.perform(post("/api/addTrackToPlaylist")
                .with(oauth2Login().authorities(new SimpleGrantedAuthority("ROLE_USER")))
                .with(oauth2Client("spotify"))
                .with(csrf())
                .param("spotifyTrackId", "123"))
                .andExpect(jsonPath("$.snapshot_id").value("snapshot-001"))
                .andExpect(status().isCreated());
    }
}
