package com.guitarpractice.practice_companion;

import com.guitarpractice.practice_companion.repository.SpotifyUserRepository;
import com.guitarpractice.practice_companion.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.core.user.OAuth2User;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    SpotifyUserRepository spotifyUserRepository;

    @InjectMocks
    UserService userService;

    @Test
    void saveUserToDatabase_user_not_already_saved(){
        OAuth2User principal = mock(OAuth2User.class);

        when(principal.getAttribute("id")).thenReturn("dcooper0");
        when(spotifyUserRepository.findBySpotifyUserId("dcooper0")).thenReturn(null);
        when(principal.getAttribute("display_name")).thenReturn("dcooper0");
        when(principal.getAttribute("email")).thenReturn("dcooper0@test.com");
        when(spotifyUserRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        userService.saveUserToDatabase(principal);
        verify(spotifyUserRepository).save(any());
    }

    /*
    public void saveUserToDatabase(OAuth2User principal) {
        String principalsSpotifyUserId = principal.getAttribute("id");
        logger.info("Saving user with spotify username {} to database:", principalsSpotifyUserId);
        if (spotifyUserRepository.findBySpotifyUserId(principalsSpotifyUserId) == null){
            SpotifyUser currentSpotifyUser = new SpotifyUser();
            currentSpotifyUser.setDisplayName(principal.getAttribute("display_name"));
            currentSpotifyUser.setSpotifyUserId(principalsSpotifyUserId);
            //Null check email as may not always be present e.g. user registered for Spotify via OAuth
            if (principal.getAttribute("email") != null){
                currentSpotifyUser.setEmail(principal.getAttribute("email"));
            }
            spotifyUserRepository.save(currentSpotifyUser);
            logger.info("SpotifyUser with spotify username {} saved to database.", principalsSpotifyUserId);
        } else {
            logger.info("SpotifyUser with spotify username {} already exists in database." , principalsSpotifyUserId);
        }
    }

     */


}
