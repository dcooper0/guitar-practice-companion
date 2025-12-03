package com.guitarpractice.practice_companion.service;

import com.guitarpractice.practice_companion.entity.SpotifyUser;
import com.guitarpractice.practice_companion.exception.SpotifyApiException;
import com.guitarpractice.practice_companion.model.request.AddToPlaylistRequest;
import com.guitarpractice.practice_companion.model.request.CreatePlaylistRequest;
import com.guitarpractice.practice_companion.model.request.FollowPlaylistRequest;
import com.guitarpractice.practice_companion.model.response.AddToPlaylistResponse;
import com.guitarpractice.practice_companion.model.response.PlaylistResponse;
import com.guitarpractice.practice_companion.model.response.SearchTracksResponse;
import com.guitarpractice.practice_companion.model.response.SpotifyTrackResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;

@Component
public class SpotifyClient {

    private final RestClient restClient;
    private final Logger logger = LoggerFactory.getLogger(SpotifyClient.class);

    public SpotifyClient(@Qualifier("spotifyRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public SpotifyTrackResponse getTrack(String trackId, String accessToken) {
        try {
            logger.info("Fetching track {} from Spotify API", trackId);
            SpotifyTrackResponse response = restClient.get()
                    .uri("/tracks/" + trackId)
                    .header("Authorization", "Bearer " + accessToken)
                    .retrieve()
                    .body(SpotifyTrackResponse.class);
            logger.info("Fetched track details: {}", response);
            return response;
        } catch (RestClientResponseException e) {
            logger.warn("Spotify API error [{}] fetching track {}: {}",
                    e.getStatusCode(), trackId, e.getResponseBodyAsString());
            throw new SpotifyApiException("Spotify API error fetching track " + trackId, e);
        } catch (Exception e) {
            logger.error("Unexpected error fetching track {}: {}", trackId, e.getMessage(), e);
            throw new SpotifyApiException("Unexpected error fetching track " + trackId, e);
        }
    }


    public List<SpotifyTrackResponse> searchForTracks(String accessToken, String artist, String song){
        logger.info("Searching for tracks via Spotify API");
        SearchTracksResponse response = restClient.get()
                .uri("/search?q=track:"
                        + song +
                        " artist:"
                        + artist +
                        "&type=track&limit=5")
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .body(new ParameterizedTypeReference<>(){});
        logger.info("Search for '{}' by '{}' returned {} results", song, artist, response.getItems().size());
        return response.getItems();
    }

    public AddToPlaylistResponse addTrackToPlaylist(String accessToken,
                                                    String playlistId,
                                                    String spotifyTrackId) {
        try {
            logger.info("Adding track {} to playlist {} via Spotify API", spotifyTrackId, playlistId);
            AddToPlaylistResponse response = restClient.post()
                    .uri("/playlists/" + playlistId + "/tracks")
                    .header("Authorization", "Bearer " + accessToken)
                    .body(AddToPlaylistRequest.addToPlaylistBySpotifyId(spotifyTrackId))
                    .retrieve()
                    .body(AddToPlaylistResponse.class);

            logger.info("Successfully added track {} to playlist {}", spotifyTrackId, playlistId);
            return response;
        } catch (RestClientResponseException e){
            if (e.getStatusCode() == HttpStatus.UNAUTHORIZED){
                logger.warn("Spotify API error, user unauthorized when adding track {} to playlist {}: {}",
                        spotifyTrackId, playlistId, e.getResponseBodyAsString());
                throw new SpotifyApiException("Spotify API unauthorized when adding track to playlist " + playlistId, e);
            }
            logger.warn("Spotify API client error [{}] when adding track {} to playlist {}: {}",
            e.getStatusCode(), spotifyTrackId, playlistId, e.getResponseBodyAsString());
            throw new SpotifyApiException("Spotify API client error (" + e.getStatusCode() + ") when adding track to playlist " + playlistId, e);
        } catch (Exception e) {
            logger.error("Unexpected error adding track {} to playlist {}: {}", spotifyTrackId, playlistId, e.getMessage(), e);
            throw new SpotifyApiException("Unexpected error adding track to playlist " + playlistId, e);
        }
    }

    public PlaylistResponse getUsersExistingPracticePlaylist(String accessToken, String practisePlaylistId) {
        try {
            logger.info("Fetching existing Spotify playlist {}", practisePlaylistId);
            PlaylistResponse response = restClient.get()
                    .uri("/playlists/" + practisePlaylistId)
                    .header("Authorization", "Bearer " + accessToken)
                    .retrieve()
                    .body(PlaylistResponse.class);
            logger.info("Playlist {} successfully fetched", practisePlaylistId);
            return response;
        } catch (RestClientResponseException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND){
                logger.warn("Spotify playlist {} not found: {}", practisePlaylistId, e.getResponseBodyAsString());
                throw new SpotifyApiException("Playlist with ID " + practisePlaylistId + " not found on Spotify", e);
            }
            logger.warn("Spotify API client error [{}] when fetching playlist {}: {}",
                    e.getStatusCode(), practisePlaylistId, e.getResponseBodyAsString());
            throw new SpotifyApiException("Spotify API error when fetching playlist " + practisePlaylistId, e);
        } catch (Exception e) {
            logger.error("Unexpected error fetching playlist {}: {}", practisePlaylistId, e.getMessage(), e);
            throw new SpotifyApiException("Unexpected error fetching playlist " + practisePlaylistId, e);
        }
    }

    public PlaylistResponse createAndGetUsersPracticePlaylist(String accessToken,
                                                              String displayName,
                                                              String spotifyId,
                                                              SpotifyUser spotifyUser){
        try {
            logger.info("Creating and retrieving new playlist for user with ID {} and displayName {}", spotifyId, displayName);
            CreatePlaylistRequest requestBody = new CreatePlaylistRequest(
                    displayName + "'s guitar practice playlist",
                    "Songs I've been practising to improve my guitar playing",
                    false);
            PlaylistResponse newPlaylist = restClient.post()
                    .uri("/users/" + spotifyId +"/playlists")
                    .body(requestBody)
                    .header("Authorization", "Bearer " + accessToken)
                    .retrieve()
                    .body(PlaylistResponse.class);
            spotifyUser.setPracticePlaylistId(newPlaylist.id());
            spotifyUser.setDisplayName(displayName);
            logger.info("Playlist created and retrieved for user with ID {} and displayName {}", spotifyId, displayName);
            return newPlaylist;
        } catch (RestClientResponseException e){
            if (e.getStatusCode() == HttpStatus.UNAUTHORIZED){
                logger.warn("Spotify API error, user unauthorized when creating playlist: {}", e.getResponseBodyAsString());
                throw new SpotifyApiException("Spotify API error, user unauthorized when creating playlist", e);
            }
            logger.warn("Spotify API Client error ({}) when creating playlist: {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new SpotifyApiException("Spotify API client error (" + e.getStatusCode() + ") when creating playlist");
        } catch (Exception e) {
            logger.error("Unexpected Spotify API error when creating playlist for user {}: {}",
                    spotifyUser.getSpotifyUserId(), e.getMessage(), e);
            throw new SpotifyApiException("Unexpected Spotify API error creating playlist", e);
        }
    }


    public boolean userFollowsPlaylist(String accessToken, String playlistId, String spotifyId) {
        logger.info("Checking if user follows their own playlist");
        boolean[] followersArray = restClient.get()
                .uri("/playlists/" + playlistId + "/followers/contains?ids=" + spotifyId)
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .body(new ParameterizedTypeReference<>(){});
        return followersArray[0];
    }


    public void followPlaylist(String accessToken, String playlistId) {
        try {
            logger.info("Setting user as a follower of their own playlist");
            restClient.put()
                    .uri("/playlists/" + playlistId + "/followers")
                    .body(new FollowPlaylistRequest(false))
                    .header("Authorization", "Bearer " + accessToken)
                    .retrieve()
                    .toBodilessEntity();
            logger.info("User now following own playlist, added to their library");
        } catch (RestClientResponseException e){
            if (e.getStatusCode() == HttpStatus.UNAUTHORIZED){
                logger.warn("Spotify API error, user unauthorized when attempting to follow playlist {} : {}", playlistId, e.getResponseBodyAsString(), e);
                throw new SpotifyApiException("Spotify API error, user unauthorized when attempting to follow playlist " + playlistId, e);
            }
            logger.warn("Spotify API client error ({}) when attempting to follow playlist with ID {}: {}", e.getStatusCode(), playlistId, e.getResponseBodyAsString(), e);
            throw new SpotifyApiException("Spotify API client error (" + e.getStatusCode() + ") when attempting to follow playlist");
        } catch (Exception e){
            logger.error("Unexpected Spotify API error attempting to follow playlist with ID {}: {}", playlistId, e.getMessage(), e);
            throw new SpotifyApiException("Unexpected Spotify API error attempting to follow playlist", e);
        }
    }
}
