package com.guitarpractice.practice_companion.service;

import com.guitarpractice.practice_companion.entity.SpotifyUser;
import com.guitarpractice.practice_companion.model.response.AddToPlaylistResponse;
import com.guitarpractice.practice_companion.model.response.PlaylistResponse;
import com.guitarpractice.practice_companion.model.response.SpotifyTrackResponse;
import com.guitarpractice.practice_companion.repository.SpotifyUserRepository;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SpotifyService {

    private final SpotifyClient spotifyClient;
    private final SpotifyUserRepository spotifyUserRepository;


    public SpotifyService(SpotifyClient spotifyClient, SpotifyUserRepository spotifyUserRepository) {
        this.spotifyClient = spotifyClient;
        this.spotifyUserRepository = spotifyUserRepository;
    }

        public SpotifyTrackResponse getTrack(String trackId, String accessToken){
            return spotifyClient.getTrack(trackId, accessToken);
        }

    public List<SpotifyTrackResponse> searchForTracks(String accessToken, String artist, String song){
        return spotifyClient.searchForTracks(accessToken, artist, song);
    }

    public AddToPlaylistResponse addTrackToPlaylist(String accessToken,
                                                    String spotifyTrackId,
                                                    OAuth2User principal) {
        SpotifyUser spotifyUser = spotifyUserRepository.findBySpotifyUserId(principal.getAttribute("id"));
        String playlistId = spotifyUser.getPracticePlaylistId();
        return spotifyClient.addTrackToPlaylist(accessToken, playlistId, spotifyTrackId);
    }


    /*
    checks database to see if practice playlist exists for given user by playlist id. Creates playlist if not
    and updates the playlist id field for the user in the database
     */
    @Transactional
    public PlaylistResponse getUsersPracticePlaylist(String accessToken, OAuth2User principal) {
        String displayName = principal.getAttribute("display_name");
        String spotifyId = principal.getAttribute("id");
        SpotifyUser spotifyUser = spotifyUserRepository.findBySpotifyUserId(spotifyId);
        PlaylistResponse playlist = null;
        if (spotifyUser.getPracticePlaylistId() != null){
            playlist = spotifyClient.getUsersExistingPracticePlaylist(accessToken, spotifyUser.getPracticePlaylistId());
            if (!spotifyClient.userFollowsPlaylist(accessToken, playlist.id(), spotifyId)){
                spotifyClient.followPlaylist(accessToken, playlist.id());
            }
        } else {
            PlaylistResponse newPlaylist = spotifyClient.createAndGetUsersPracticePlaylist(accessToken, displayName, spotifyId, spotifyUser);
            spotifyUserRepository.save(spotifyUser);
            playlist = newPlaylist;
        }
        return playlist;
    }

}
