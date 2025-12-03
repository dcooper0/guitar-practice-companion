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

    public void saveUserToDatabase(OAuth2User principal) {
        String principalsSpotifyUserId = principal.getAttribute("id");
        if (spotifyUserRepository.findBySpotifyUserId(principalsSpotifyUserId) == null){
            SpotifyUser currentSpotifyUser = new SpotifyUser();
            currentSpotifyUser.setDisplayName(principal.getAttribute("display_name"));
            currentSpotifyUser.setSpotifyUserId(principalsSpotifyUserId);
            if (principal.getAttribute("email") != null){
                currentSpotifyUser.setEmail(principal.getAttribute("email"));
            }
            spotifyUserRepository.save(currentSpotifyUser);
        }
    }

    public SpotifyUser findBySpotifyUserId(String spotifyUserId){
        return spotifyUserRepository.findBySpotifyUserId(spotifyUserId);
    }
}
