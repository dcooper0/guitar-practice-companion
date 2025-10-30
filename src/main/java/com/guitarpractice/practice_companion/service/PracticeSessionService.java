package com.guitarpractice.practice_companion.service;

import com.guitarpractice.practice_companion.entity.PracticeSession;
import com.guitarpractice.practice_companion.entity.SpotifyTrack;
import com.guitarpractice.practice_companion.exception.PracticeSessionNotFoundException;
import com.guitarpractice.practice_companion.exception.UnauthorisedActionException;
import com.guitarpractice.practice_companion.model.response.PlaylistResponse;
import com.guitarpractice.practice_companion.model.response.SpotifyTrackResponse;
import com.guitarpractice.practice_companion.repository.PracticeSessionRepository;
import com.guitarpractice.practice_companion.repository.SpotifyTrackRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Optional;

@Service
public class PracticeSessionService {

    private final PracticeSessionRepository practiceSessionRepository;
    private final SpotifyTrackRepository spotifyTrackRepository;
    private final SpotifyService spotifyService;
    private final UserService userService;

    public PracticeSessionService(PracticeSessionRepository practiceSessionRepository,
                                  SpotifyTrackRepository spotifyTrackRepository,
                                  @Qualifier("spotifyRestClient")RestClient restClient,
                                  SpotifyService spotifyService,
                                  UserService userService) {
        this.practiceSessionRepository = practiceSessionRepository;
        this.spotifyTrackRepository = spotifyTrackRepository;
        this.spotifyService = spotifyService;
        this.userService = userService;
    }

    @Transactional
    public PracticeSession recordPracticeSession(String accessToken,
                                                 OAuth2User principal,
                                                 PracticeSession practiceSession) {
        if (!spotifyTrackRepository.existsBySpotifyId(practiceSession.getSpotifyTrackId())) {
            SpotifyTrackResponse response = spotifyService.getTrack(practiceSession.getSpotifyTrackId(), accessToken);
            spotifyTrackRepository.save(
                    new SpotifyTrack(practiceSession.getSpotifyTrackId(), response.name(), response.artists().get(0).name())
            );
        }
        practiceSession.setSpotifyUser(userService.findBySpotifyUserId(principal.getAttribute("id")));
        PlaylistResponse playlistResponse = spotifyService.getUsersPracticePlaylist(accessToken, principal);
        boolean playListAlreadyContainsTrack = false;
        for (PlaylistResponse.Item item : playlistResponse.tracks().items()){
            if (item.track().id().equals(practiceSession.getSpotifyTrackId())) {
                playListAlreadyContainsTrack = true;
                break;
            }
        }
        if (!playListAlreadyContainsTrack) {
            spotifyService.addTrackToPlaylist(accessToken, practiceSession.getSpotifyTrackId(), principal);
        }
        return this.practiceSessionRepository.save(practiceSession);
    }

    public List<PracticeSession> findPracticeSessionsBySpotifyUserId(String spotifyUserId) {
        return practiceSessionRepository.findBySpotifyUser_spotifyUserIdOrderByDateDesc(spotifyUserId);
    }

    @Transactional
    public PracticeSession deletePracticeSessionById(OAuth2User principal, Long practiceSessionId) {
        Optional<PracticeSession> optionalPracticeSession = practiceSessionRepository.findById(practiceSessionId);
        if (optionalPracticeSession.isPresent()){
            PracticeSession toDelete = optionalPracticeSession.get();
            if (principal.getAttribute("id").equals(toDelete.getSpotifyUser().getSpotifyUserId())){
                practiceSessionRepository.delete(toDelete);
                return toDelete;
            } else {
                throw new UnauthorisedActionException("Cannot delete other user's practice session.");
            }
        } else {
            throw new PracticeSessionNotFoundException("Practice Session with id " + practiceSessionId + " not found.");
        }
    }

    @Transactional
    public PracticeSession updatePracticeSession(PracticeSession updatedPracticeSession,
                                                     OAuth2User principal){
        PracticeSession existing = practiceSessionRepository.findById(updatedPracticeSession.getId())
                .orElseThrow(() -> new PracticeSessionNotFoundException
                        ("Practice Session with id " + updatedPracticeSession.getId() + " not found."));

        if (!existing.getSpotifyUser().getSpotifyUserId().equals(principal.getAttribute("id"))){
            throw new UnauthorisedActionException("Cannot edit another user's practice session.");
        }

        existing.setSpotifyTrackId(updatedPracticeSession.getSpotifyTrackId());
        existing.setDate(updatedPracticeSession.getDate());
        existing.setArtist(updatedPracticeSession.getArtist());
        existing.setTrackName(updatedPracticeSession.getTrackName());
        existing.setDurationMinutes(updatedPracticeSession.getDurationMinutes());
        existing.setNotes(updatedPracticeSession.getNotes());
        existing.setDifficulty(updatedPracticeSession.getDifficulty());

        return practiceSessionRepository.save(existing);
    }
}
