package com.guitarpractice.practice_companion.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient spotifyRestClient(RestClient.Builder builder){
        return builder.
                baseUrl("https://api.spotify.com/v1").
                build();
    }
}
