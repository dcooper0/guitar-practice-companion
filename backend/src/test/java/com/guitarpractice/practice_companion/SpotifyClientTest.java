package com.guitarpractice.practice_companion;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.guitarpractice.practice_companion.entity.SpotifyUser;
import com.guitarpractice.practice_companion.exception.SpotifyApiException;
import com.guitarpractice.practice_companion.model.response.AddToPlaylistResponse;
import com.guitarpractice.practice_companion.model.response.PlaylistResponse;
import com.guitarpractice.practice_companion.model.response.SearchTracksResponse;
import com.guitarpractice.practice_companion.model.response.SpotifyTrackResponse;
import com.guitarpractice.practice_companion.service.SpotifyClient;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

public class SpotifyClientTest {

    static MockWebServer server;
    SpotifyClient spotifyClient;


    @BeforeAll
    static void setUp() throws IOException {
        server = new MockWebServer();
        server.start();
    }

    @AfterAll
    static void tearDown() throws IOException {
        server.shutdown();
    }

    @BeforeEach
    void init() throws InterruptedException {
        RestClient restClient = RestClient.builder().baseUrl(server.url("/").toString()).build();
        spotifyClient = new SpotifyClient(restClient);
        while(true){
            RecordedRequest request = server.takeRequest(0, TimeUnit.MILLISECONDS);
            if (request == null) break;
        }
    }

    @Test
    void getTrack_returns_track() throws Exception {
        SpotifyTrackResponse mockResponse = new SpotifyTrackResponse("123", null, 1, null, null);

        server.enqueue(new MockResponse().setBody(new ObjectMapper().writeValueAsString(mockResponse))
                .addHeader("Content-Type", "application/json"));

        SpotifyTrackResponse actualResponse = spotifyClient.getTrack("123", "access");
        assertEquals("123", actualResponse.id());

        RecordedRequest recordedRequest = server.takeRequest();
        assertEquals("GET", recordedRequest.getMethod());
        assertEquals("/tracks/123", recordedRequest.getPath());
        assertEquals("Bearer access", recordedRequest.getHeader("Authorization"));
    }

    @Test
    void getTrack_throws_API_exception() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(502).addHeader("Content-Type", "application/json"));
        assertThrows(SpotifyApiException.class, () -> spotifyClient.getTrack("123", "access"));
    }

    @Test
    void getTrack_throws_generic_exception() throws Exception {
        server.enqueue(new MockResponse().setBody("invalid json").addHeader("Content-Type", "application/json"));
        assertThrows(Exception.class, () -> spotifyClient.getTrack("123", "access"));
    }


    @Test
    void searchForTracks_returns_results() throws Exception {
        List<SpotifyTrackResponse> mockListOfTracks = new ArrayList<>();
        SpotifyTrackResponse pinkFloydDogs = new SpotifyTrackResponse(
                "123",
                "Dogs",
                18000,
                new SpotifyTrackResponse.AlbumSummary("Animals", "4141532"),
                List.of(new SpotifyTrackResponse.ArtistSummary("Pink Floyd", "90592352"))
        );
        mockListOfTracks.add(pinkFloydDogs);
        SearchTracksResponse mockSearchResults = new SearchTracksResponse(new SearchTracksResponse.Tracks(mockListOfTracks));

        server.enqueue(new MockResponse().setBody(new ObjectMapper().writeValueAsString(mockSearchResults))
                .addHeader("Content-Type", "application/json"));

        List<SpotifyTrackResponse> actualResults = spotifyClient.searchForTracks("access", "Pink Floyd", "Dogs");
        SpotifyTrackResponse actualResult = actualResults.get(0);
        assertEquals("Dogs", actualResult.name());

        RecordedRequest recordedRequest = server.takeRequest();
        assertEquals("GET", recordedRequest.getMethod());
        assertEquals("Bearer access", recordedRequest.getHeader("Authorization"));
        assertEquals("/search?q=track:Dogs%20artist:Pink%20Floyd&type=track&limit=5", recordedRequest.getPath());
    }

    @Test
    void addTrackToPlaylist_adds_successfully() throws JsonProcessingException {
        AddToPlaylistResponse mockResponse = new AddToPlaylistResponse("snapshot-001");
        server.enqueue(new MockResponse().setBody(new ObjectMapper().writeValueAsString(mockResponse))
                .addHeader("Content-Type", "application/json"));

        AddToPlaylistResponse actual = spotifyClient.addTrackToPlaylist
                ("access", "playlist1", "SEFSEO$");
        assertEquals("snapshot-001", actual.snapshot_id());
    }

    @Test
    void addTrackToPlaylist_unauthorized() throws JsonProcessingException {
        server.enqueue(new MockResponse().setResponseCode(401));
        assertThrows(SpotifyApiException.class,
                () -> spotifyClient.addTrackToPlaylist("access", "playlist1", "SEFSEO$")
                );
    }

    @Test
    void addTrackToPlaylist_api_error() throws JsonProcessingException {
        server.enqueue(new MockResponse().setResponseCode(500));
        assertThrows(SpotifyApiException.class,
                () -> spotifyClient.addTrackToPlaylist("access", "playlist1", "SEFSEO$")
        );
    }

    @Test
    void getUsersExistingPracticePlaylist_returns_playlist() throws JsonProcessingException {
        PlaylistResponse mockResponse = new PlaylistResponse("1234", "dcooper0's practice playlist",
                new PlaylistResponse.Owner("dcooper0"), null);

        server.enqueue(new MockResponse().setBody(new ObjectMapper().writeValueAsString(mockResponse))
                .addHeader("Content-Type", "application/json"));

        PlaylistResponse actualResponse = spotifyClient.getUsersExistingPracticePlaylist(
                "accessToken", "1234");

        assertEquals("1234", actualResponse.id());
    }

    @Test
    void getUsersExistingPracticePlaylist_not_found(){
        PlaylistResponse mockResponse = new PlaylistResponse("1234", "dcooper0's practice playlist",
                new PlaylistResponse.Owner("dcooper0"), null);
        server.enqueue(new MockResponse().setResponseCode(404));
        assertThrows(SpotifyApiException.class, () -> spotifyClient.getUsersExistingPracticePlaylist("access", "Playlist1"));
    }

    @Test
    void getUsersExistingPracticePlaylist_api_error(){
        PlaylistResponse mockResponse = new PlaylistResponse("1234", "dcooper0's practice playlist",
                new PlaylistResponse.Owner("dcooper0"), null);
        server.enqueue(new MockResponse().setResponseCode(500));
        assertThrows(SpotifyApiException.class, () -> spotifyClient.getUsersExistingPracticePlaylist("access", "Playlist1"));
    }

    @Test
    void createAndGetUsersPracticePlaylist_creates_and_returns_playlist() throws JsonProcessingException, InterruptedException {
        PlaylistResponse mockPlaylistResponse = new PlaylistResponse("1234", "dcooper0's guitar practice playlist",
                new PlaylistResponse.Owner("dcooper0"), null);
        server.enqueue(new MockResponse().setBody(new ObjectMapper().writeValueAsString(mockPlaylistResponse))
                .addHeader("Content-Type", "application/json"));

        SpotifyUser spotifyUser = new SpotifyUser();
        spotifyClient.createAndGetUsersPracticePlaylist
                ("accessToken", "dcooper0", "dcooper0", spotifyUser);

        RecordedRequest recordedRequest = server.takeRequest();
        assertEquals("POST", recordedRequest.getMethod());
        assertEquals("Bearer accessToken", recordedRequest.getHeader("Authorization"));
        assertEquals("/users/dcooper0/playlists", recordedRequest.getPath());

        String body = recordedRequest.getBody().readUtf8();
        System.out.println(body);
        assertTrue(body.contains("dcooper0's guitar practice playlist"));
        assertTrue(body.contains("Songs I've been practising to improve my guitar playing"));

        assertEquals("1234", spotifyUser.getPracticePlaylistId());
        assertEquals("dcooper0", spotifyUser.getDisplayName());
    }


    @Test
    void createAndGetUsersPracticePlaylist_unauthorized_exception() throws JsonProcessingException, InterruptedException {
        server.enqueue(new MockResponse().setResponseCode(401));

        SpotifyUser spotifyUser = new SpotifyUser();
        SpotifyApiException e = assertThrows(SpotifyApiException.class, () -> spotifyClient.createAndGetUsersPracticePlaylist
                ("accessToken", "dcooper0", "dcooper0", spotifyUser));
        assertTrue(e.getMessage().contains("Spotify API error, user unauthorized when creating playlist"));

        RecordedRequest recordedRequest = server.takeRequest();
        System.out.println(recordedRequest);
        assertEquals("POST", recordedRequest.getMethod());
        assertEquals("Bearer accessToken", recordedRequest.getHeader("Authorization"));
        assertEquals("/users/dcooper0/playlists", recordedRequest.getPath());

        String body = recordedRequest.getBody().readUtf8();
        System.out.println(body);
        assertTrue(body.contains("dcooper0's guitar practice playlist"));
        assertTrue(body.contains("Songs I've been practising to improve my guitar playing"));

        assertNull(spotifyUser.getPracticePlaylistId());
        assertNull(spotifyUser.getDisplayName());
    }

    @Test
    void createAndGetUsersPracticePlaylist_throws_generic_exception() throws Exception {
        server.enqueue(new MockResponse().setBody("invalid json").addHeader("Content-Type", "application/json"));

        SpotifyUser spotifyUser = new SpotifyUser();
        SpotifyApiException e = assertThrows(SpotifyApiException.class, () -> spotifyClient.createAndGetUsersPracticePlaylist
                ("accessToken", "dcooper0", "dcooper0", spotifyUser));
        assertTrue(e.getMessage().contains("Unexpected Spotify API error creating playlist"));
    }


    @Test
    void followPlaylist_follows_successfully() throws InterruptedException {
        server.enqueue(new MockResponse().setResponseCode(200));
        spotifyClient.followPlaylist("accessToken", "1234");
        RecordedRequest recordedRequest = server.takeRequest();
        assertEquals("PUT", recordedRequest.getMethod());
        assertEquals("/playlists/1234/followers", recordedRequest.getPath());
        assertEquals("Bearer accessToken", recordedRequest.getHeader("Authorization"));
        assertTrue(recordedRequest.getBody().readUtf8().contains("\"public\":false"));
    }


    /*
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
     */



}