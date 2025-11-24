package com.guitarpractice.practice_companion.service;

import com.guitarpractice.practice_companion.entity.PracticeSession;
import com.guitarpractice.practice_companion.entity.SpotifyTrack;
import com.guitarpractice.practice_companion.entity.SpotifyUser;
import com.guitarpractice.practice_companion.exception.PracticeSessionNotFoundException;
import com.guitarpractice.practice_companion.exception.UnauthorisedActionException;
import com.guitarpractice.practice_companion.model.dto.CreatePracticeSessionDTO;
import com.guitarpractice.practice_companion.model.dto.PracticeSessionDTO;
import com.guitarpractice.practice_companion.model.response.PlaylistResponse;
import com.guitarpractice.practice_companion.model.response.SpotifyTrackResponse;
import com.guitarpractice.practice_companion.repository.PracticeSessionRepository;
import com.guitarpractice.practice_companion.repository.SpotifyTrackRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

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
    public PracticeSessionDTO recordPracticeSession(String accessToken,
                                                    OAuth2User principal,
                                                    CreatePracticeSessionDTO dto) {
        PracticeSession session = createSessionFromDTO(dto);
        if (!spotifyTrackRepository.existsBySpotifyId(dto.spotifyTrackId())) {
            SpotifyTrackResponse response = spotifyService.getTrack(dto.spotifyTrackId(), accessToken);
            session.setArtist(response.artists().get(0).name());
            session.setTrackName(response.name());
            spotifyTrackRepository.save(
                    new SpotifyTrack(dto.spotifyTrackId(), response.name(), response.artists().get(0).name())
            );
        } else {
            SpotifyTrack storedTrack = spotifyTrackRepository.findBySpotifyId(dto.spotifyTrackId());
            session.setArtist(storedTrack.getArtist());
            session.setTrackName(storedTrack.getTrackName());
        }
        session.setSpotifyUser(userService.findBySpotifyUserId(principal.getAttribute("id")));
        PlaylistResponse playlistResponse = spotifyService.getUsersPracticePlaylist(accessToken, principal);
        boolean playListAlreadyContainsTrack = false;
        for (PlaylistResponse.Item item : playlistResponse.tracks().items()){
            if (item.track().id().equals(session.getSpotifyTrackId())) {
                playListAlreadyContainsTrack = true;
                break;
            }
        }
        if (!playListAlreadyContainsTrack) {
            spotifyService.addTrackToPlaylist(accessToken, session.getSpotifyTrackId(), principal);
        }
        return sessionToDTO(this.practiceSessionRepository.save(session));
    }

    public List<PracticeSessionDTO> findPracticeSessionsBySpotifyUserId(String spotifyUserId) {
        List<PracticeSession> sessions = practiceSessionRepository.findBySpotifyUser_spotifyUserIdOrderByIdDesc(spotifyUserId);
        return sessions.stream().map(this::sessionToDTO).toList();
    }

    public PracticeSessionDTO sessionToDTO(PracticeSession session){
        return new PracticeSessionDTO(
                session.getId(),
                session.getDate().toString(),
                session.getDurationMinutes(),
                session.getDifficulty(),
                session.getNotes(),
                new PracticeSessionDTO.Track(session.getSpotifyTrackId(),
                        session.getTrackName(), session.getArtist()));
    }

    public PracticeSession createSessionFromDTO(CreatePracticeSessionDTO dto) {
        PracticeSession session = new PracticeSession();
        session.setSpotifyTrackId(dto.spotifyTrackId());
        session.setDate(LocalDate.parse(dto.date()));
        session.setDurationMinutes(dto.durationMinutes());
        session.setDifficulty(dto.difficulty());
        session.setNotes(dto.notes());
        return session;
    }

    @Transactional
    public void deletePracticeSessionById(OAuth2User principal, Long practiceSessionId) {
        PracticeSession toDelete = practiceSessionRepository.findById(practiceSessionId)
                .orElseThrow(() -> new PracticeSessionNotFoundException(
                        "Practice Session with id " + practiceSessionId + " not found."));

        if (!principal.getAttribute("id").equals(toDelete.getSpotifyUser().getSpotifyUserId())) {
            throw new UnauthorisedActionException("Cannot delete other user's practice session.");
        }

        SpotifyUser user = toDelete.getSpotifyUser();
        user.getPracticeSessions().remove(toDelete);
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

    public PracticeSessionDTO updatePracticeSession(Long practiceSessionId, Map<String, String> updatedFields, OAuth2User principal) {
        PracticeSession session = practiceSessionRepository.findById(practiceSessionId).
                orElseThrow(() -> new IllegalArgumentException("Not found"));

        if (!principal.getAttribute("id").equals(session.getSpotifyUser().getSpotifyUserId())){
            throw new UnauthorisedActionException("Cannot edit another user's practice session");
        }
        
        session.setNotes(updatedFields.get("notes"));
        session.setDate(LocalDate.parse(updatedFields.get("date")));
        session.setDifficulty(Integer.parseInt(updatedFields.get("difficulty")));
        session.setDurationMinutes(Integer.parseInt(updatedFields.get("durationMinutes")));
        practiceSessionRepository.save(session);
        return sessionToDTO(session);
    }
}
