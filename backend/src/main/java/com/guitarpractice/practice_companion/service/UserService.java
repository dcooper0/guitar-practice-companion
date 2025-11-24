package com.guitarpractice.practice_companion.service;

import com.guitarpractice.practice_companion.entity.SpotifyUser;
import com.guitarpractice.practice_companion.repository.SpotifyUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;

@Component
public class UserService {


    private final SpotifyUserRepository spotifyUserRepository;
    private final Logger logger = LoggerFactory.getLogger(UserService.class);

    @Autowired
    public UserService(SpotifyUserRepository spotifyUserRepository) {
        this.spotifyUserRepository = spotifyUserRepository;

    }

    //save the user to DB after they log in, if not already in it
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

    public SpotifyUser findBySpotifyUserId(String spotifyUserId){
        return spotifyUserRepository.findBySpotifyUserId(spotifyUserId);
    }
}
