package com.guitarpractice.practice_companion;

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
import com.guitarpractice.practice_companion.service.PracticeSessionService;
import com.guitarpractice.practice_companion.service.SpotifyService;
import com.guitarpractice.practice_companion.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PracticeSessionServiceTest {

    @Mock
    PracticeSessionRepository practiceSessionRepository;

    @Mock
    SpotifyTrackRepository spotifyTrackRepository;

    @Mock
    RestClient restClient;

    @Mock
    SpotifyService spotifyService;

    @Mock
    UserService userService;

    @InjectMocks
    PracticeSessionService practiceSessionService;

    @Test
    void createSessionFromDTO_sets_all_fields(){
        CreatePracticeSessionDTO dto = new CreatePracticeSessionDTO(
                "WANse234787",
                "2025-11-24",
                "notes",
                30,
                5);

        PracticeSession sessionFromDTO = practiceSessionService.createSessionFromDTO(dto);

        assertEquals("WANse234787", sessionFromDTO.getSpotifyTrackId());
        assertEquals("2025-11-24", sessionFromDTO.getDate().toString());
        assertEquals("notes", sessionFromDTO.getNotes());
        assertEquals(30, sessionFromDTO.getDurationMinutes());
        assertEquals(5, sessionFromDTO.getDifficulty());
    }

    @Test
    void sessionToDTO_sets_all_fields(){
        PracticeSession session = new PracticeSession();
        session.setId(1L);
        session.setDate(LocalDate.parse("2025-11-24"));
        session.setDurationMinutes(60);
        session.setDifficulty(9);
        session.setNotes("Very difficult");
        session.setTrackName("Tender Surrender");
        session.setArtist("Steve Vai");
        session.setSpotifyTrackId("EFHjsehf733");

        PracticeSessionDTO sessionDTO = practiceSessionService.sessionToDTO(session);

        assertEquals(1L, sessionDTO.id());
        assertEquals("2025-11-24", sessionDTO.date());
        assertEquals(60, sessionDTO.durationMinutes());
        assertEquals(9, sessionDTO.difficulty());
        assertEquals("Very difficult", sessionDTO.notes());
        assertEquals("Tender Surrender", sessionDTO.track().name());
        assertEquals("Steve Vai", sessionDTO.track().artist());
        assertEquals("EFHjsehf733", sessionDTO.track().spotifyId());
    }

    @Test
    void recordPracticeSession_saves_entity_where_track_not_in_db(){
        //MY VERSION FROM MEMORY(ISH)
        //mock object needed
        OAuth2User principal = mock(OAuth2User.class);

        //setting up real objects needed
        SpotifyUser spotifyUser = new SpotifyUser(); spotifyUser.setSpotifyUserId("dcooper0");
        CreatePracticeSessionDTO dto = new CreatePracticeSessionDTO("WANse234787","2025-11-24","notes",30,5);
        SpotifyTrackResponse spotifyTrackResponse = new SpotifyTrackResponse("WANse234787","Some Song",180000,new SpotifyTrackResponse.AlbumSummary("Some Album", "album123"),List.of(new SpotifyTrackResponse.ArtistSummary("Some Artist", "artist123")));
        PlaylistResponse emptyPlaylist = new PlaylistResponse("playlist1","empty",new PlaylistResponse.Owner("me"),new PlaylistResponse.Tracks(List.of()));

        //mock behaviours
        when(principal.getAttribute("id")).thenReturn("dcooper0");
        when(spotifyTrackRepository.existsBySpotifyId(anyString())).thenReturn(false);
        when(spotifyService.getTrack(eq("WANse234787"), anyString())).thenReturn(spotifyTrackResponse);
        when(practiceSessionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(userService.findBySpotifyUserId("dcooper0")).thenReturn(spotifyUser);
        when(spotifyService.getUsersPracticePlaylist(anyString(), eq(principal))).thenReturn(emptyPlaylist);

        //execute and assert
        PracticeSessionDTO result = practiceSessionService.recordPracticeSession("accessToken", principal, dto);
        assertEquals("WANse234787", result.track().spotifyId());
        verify(practiceSessionRepository).save(any());
    }

    @Test
    void recordPracticeSession_saves_entity_where_track_is_in_db(){
        OAuth2User principal = mock(OAuth2User.class);

        SpotifyUser spotifyUser = new SpotifyUser(); spotifyUser.setSpotifyUserId("dcooper0");
        CreatePracticeSessionDTO dto = new CreatePracticeSessionDTO("WANse234787","2025-11-24","notes",30,5);
        SpotifyTrack spotifyTrack = new SpotifyTrack("WANse234787", "Some Song", "Some Artist");
        PlaylistResponse emptyPlaylist = new PlaylistResponse("playlist1","empty",new PlaylistResponse.Owner("me"),new PlaylistResponse.Tracks(List.of()));

        //mock behaviours
        when(principal.getAttribute("id")).thenReturn("dcooper0");
        when(spotifyTrackRepository.existsBySpotifyId(anyString())).thenReturn(true);
        when(spotifyTrackRepository.findBySpotifyId("WANse234787")).thenReturn(spotifyTrack);
        when(practiceSessionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(userService.findBySpotifyUserId("dcooper0")).thenReturn(spotifyUser);
        when(spotifyService.getUsersPracticePlaylist(anyString(), eq(principal))).thenReturn(emptyPlaylist);

        //execute and assert
        PracticeSessionDTO result = practiceSessionService.recordPracticeSession("accessToken", principal, dto);
        assertEquals("WANse234787", result.track().spotifyId());
        verify(practiceSessionRepository).save(any());
        verify(spotifyTrackRepository).findBySpotifyId("WANse234787");
        verify(spotifyService, never()).getTrack(any(), any());
    }


    @Test
    void deleteSessionById_deletes_session_successfully(){
        OAuth2User principal = mock(OAuth2User.class);
        PracticeSession practiceSession = new PracticeSession();
        SpotifyUser spotifyUser = new SpotifyUser();
        spotifyUser.setSpotifyUserId("dcooper0");
        spotifyUser.getPracticeSessions().add(practiceSession);
        practiceSession.setSpotifyUser(spotifyUser);

        when(practiceSessionRepository.findById(1L)).thenReturn(Optional.of(practiceSession));
        when(principal.getAttribute("id")).thenReturn("dcooper0");

        assertEquals(1, spotifyUser.getPracticeSessions().size());
        practiceSessionService.deletePracticeSessionById(principal, 1L);
        assertEquals(0, spotifyUser.getPracticeSessions().size());
    }

    @Test
    void deleteSessionById_session_not_found(){
        OAuth2User principal = mock(OAuth2User.class);
        when(practiceSessionRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(PracticeSessionNotFoundException.class, () -> practiceSessionService.deletePracticeSessionById(principal, 1L));
    }

    @Test
    void deleteSessionById_prevents_deleting_another_users_session(){
        OAuth2User principal = mock(OAuth2User.class);
        PracticeSession practiceSession = new PracticeSession();
        SpotifyUser spotifyUser = new SpotifyUser();
        spotifyUser.setSpotifyUserId("dcooper1");
        spotifyUser.getPracticeSessions().add(practiceSession);
        practiceSession.setSpotifyUser(spotifyUser);

        when(practiceSessionRepository.findById(1L)).thenReturn(Optional.of(practiceSession));
        when(principal.getAttribute("id")).thenReturn("dcooper0");

        assertThrows(UnauthorisedActionException.class, () -> practiceSessionService.deletePracticeSessionById(principal, 1L));
    }

    @Test
    void updateSessionById_session_not_found(){
        OAuth2User principal = mock(OAuth2User.class);
        PracticeSessionDTO updatedFields = new PracticeSessionDTO
                (1L, "2025-12-01", 6, 10, "test", null);
        when(practiceSessionRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(PracticeSessionNotFoundException.class,
                () -> practiceSessionService.updatePracticeSession(1L, updatedFields, principal));
    }

    @Test
    void updateSessionById_prevents_updating_another_users_session(){
        OAuth2User principal = mock(OAuth2User.class);
        PracticeSessionDTO updatedFields = new PracticeSessionDTO
                (1L, "2025-12-01", 6, 10, "test", null);
        SpotifyUser spotifyUser = new SpotifyUser();
        spotifyUser.setSpotifyUserId("dcooper1");
        PracticeSession practiceSession = new PracticeSession();
        practiceSession.setSpotifyUser(spotifyUser);

        when(principal.getAttribute("id")).thenReturn("dcooper0");
        when(practiceSessionRepository.findById(1L)).thenReturn(Optional.of(practiceSession));
        assertThrows(UnauthorisedActionException.class,
                () -> practiceSessionService.updatePracticeSession(1L, updatedFields, principal));
    }

    @Test
    void updateSessionById_updates_successfully(){
        OAuth2User principal = mock(OAuth2User.class);
        SpotifyUser spotifyUser = new SpotifyUser();
        spotifyUser.setSpotifyUserId("dcooper0");

        PracticeSession practiceSession = new PracticeSession();
        practiceSession.setSpotifyUser(spotifyUser);
        practiceSession.setNotes("original notes");
        practiceSession.setDate(LocalDate.of(2025, 11, 27));
        practiceSession.setDifficulty(6);
        practiceSession.setDurationMinutes(30);

        PracticeSessionDTO updatedFields = new PracticeSessionDTO
                (1L, "2025-11-26", 10, 5, "updated notes", null);

        when(principal.getAttribute("id")).thenReturn("dcooper0");
        when(practiceSessionRepository.findById(1L)).thenReturn(Optional.of(practiceSession));

        assertEquals("original notes", practiceSession.getNotes());
        assertEquals("2025-11-27", practiceSession.getDate().toString());
        assertEquals(6, practiceSession.getDifficulty());
        assertEquals(30, practiceSession.getDurationMinutes());
        PracticeSessionDTO updatedSession = practiceSessionService.updatePracticeSession(1L, updatedFields, principal);
        assertEquals(updatedSession.notes(), updatedFields.notes());
        assertEquals(updatedSession.date(), updatedFields.date());
        assertEquals(updatedSession.difficulty(), updatedFields.difficulty());
        assertEquals(updatedSession.durationMinutes(), updatedFields.durationMinutes());
    }

/*
    public PracticeSessionDTO updatePracticeSession(Long practiceSessionId, Map<String, String> updatedFields, OAuth2User principal) {
        PracticeSession session = practiceSessionRepository.findById(practiceSessionId).
                orElseThrow(() -> new PracticeSessionNotFoundException("Not found"));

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
 */
}
