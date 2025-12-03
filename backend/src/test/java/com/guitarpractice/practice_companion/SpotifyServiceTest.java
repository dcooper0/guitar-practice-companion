package com.guitarpractice.practice_companion;

import com.guitarpractice.practice_companion.entity.SpotifyUser;
import com.guitarpractice.practice_companion.model.response.AddToPlaylistResponse;
import com.guitarpractice.practice_companion.model.response.PlaylistResponse;
import com.guitarpractice.practice_companion.repository.SpotifyUserRepository;
import com.guitarpractice.practice_companion.service.SpotifyClient;
import com.guitarpractice.practice_companion.service.SpotifyService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.core.user.OAuth2User;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SpotifyServiceTest {

    @Mock
    SpotifyClient spotifyClient;

    @Mock
    SpotifyUserRepository spotifyUserRepository;

    @InjectMocks
    SpotifyService spotifyService;

    @Test
    void addTrackToPlaylist_adds_track_successfully(){
        OAuth2User principal = mock(OAuth2User.class);
        SpotifyUser spotifyUser = new SpotifyUser();
        spotifyUser.setSpotifyUserId("dcooper0");
        spotifyUser.setPracticePlaylistId("1234");

        when(principal.getAttribute("id")).thenReturn("dcooper0");
        when(spotifyUserRepository.findBySpotifyUserId("dcooper0")).thenReturn(spotifyUser);
        when(spotifyClient.addTrackToPlaylist
                ("accessToken", "1234", "qwe123"))
                .thenReturn(new AddToPlaylistResponse("added"));

        AddToPlaylistResponse response = spotifyService.addTrackToPlaylist("accessToken", "qwe123", principal);

        assertEquals("added", response.snapshot_id());
        verify(spotifyClient).addTrackToPlaylist("accessToken", "1234", "qwe123");
    }

    @Test
    void getUsersPracticePlaylist_returns_existing_playlist_and_is_not_following(){
        OAuth2User principal = mock(OAuth2User.class);
        SpotifyUser spotifyUser = new SpotifyUser();
        spotifyUser.setSpotifyUserId("dcooper0");
        spotifyUser.setPracticePlaylistId("1234");

        when(principal.getAttribute("display_name")).thenReturn("dcooper0");
        when(principal.getAttribute("id")).thenReturn("dcooper0");
        when(spotifyUserRepository.findBySpotifyUserId("dcooper0")).thenReturn(spotifyUser);
        when(spotifyClient.getUsersExistingPracticePlaylist("accessToken", "1234"))
                .thenReturn(new PlaylistResponse("1234", "dcooper0's practice playlist",
                        new PlaylistResponse.Owner("dcooper0"), null));
        when(spotifyClient.userFollowsPlaylist("accessToken", "1234", "dcooper0")).thenReturn(false);

        PlaylistResponse response = spotifyService.getUsersPracticePlaylist("accessToken", principal);

        assertEquals("dcooper0's practice playlist", response.name());
        verify(spotifyClient).followPlaylist("accessToken", "1234");
        verify(spotifyClient).getUsersExistingPracticePlaylist("accessToken", "1234");
        verify(spotifyClient).userFollowsPlaylist("accessToken", "1234", "dcooper0");
    }


    @Test
    void getUsersPracticePlaylist_returns_existing_playlist_already_following(){
        OAuth2User principal = mock(OAuth2User.class);
        SpotifyUser spotifyUser = new SpotifyUser();
        spotifyUser.setSpotifyUserId("dcooper0");
        spotifyUser.setPracticePlaylistId("1234");

        when(principal.getAttribute("display_name")).thenReturn("dcooper0");
        when(principal.getAttribute("id")).thenReturn("dcooper0");
        when(spotifyUserRepository.findBySpotifyUserId("dcooper0")).thenReturn(spotifyUser);
        when(spotifyClient.getUsersExistingPracticePlaylist("accessToken", "1234"))
                .thenReturn(new PlaylistResponse("1234", "dcooper0's practice playlist",
                        new PlaylistResponse.Owner("dcooper0"), null));
        when(spotifyClient.userFollowsPlaylist("accessToken", "1234", "dcooper0")).thenReturn(true);

        PlaylistResponse response = spotifyService.getUsersPracticePlaylist("accessToken", principal);

        assertEquals("dcooper0's practice playlist", response.name());
        verify(spotifyClient).getUsersExistingPracticePlaylist("accessToken", "1234");
        verify(spotifyClient).userFollowsPlaylist("accessToken", "1234", "dcooper0");
    }

    @Test
    void getUsersPracticePlaylist_saves_new_when_playlist_absent(){
        OAuth2User principal = mock(OAuth2User.class);
        SpotifyUser spotifyUser = new SpotifyUser();
        spotifyUser.setSpotifyUserId("dcooper0");
        spotifyUser.setPracticePlaylistId(null);

        when(principal.getAttribute("display_name")).thenReturn("dcooper0");
        when(principal.getAttribute("id")).thenReturn("dcooper0");
        when(spotifyUserRepository.findBySpotifyUserId("dcooper0")).thenReturn(spotifyUser);
        when(spotifyClient.createAndGetUsersPracticePlaylist(
                "accessToken", "dcooper0","dcooper0", spotifyUser)).thenReturn
                (new PlaylistResponse("1234","new playlist",new PlaylistResponse.Owner("dcooper0"),
                        null));
        when(spotifyUserRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        PlaylistResponse response = spotifyService.getUsersPracticePlaylist("accessToken", principal);

        assertEquals("new playlist", response.name());
        verify(spotifyClient).createAndGetUsersPracticePlaylist("accessToken",
                principal.getAttribute("display_name"),
                principal.getAttribute("id"), spotifyUser);
        verify(spotifyUserRepository).save(any());
    }
}
