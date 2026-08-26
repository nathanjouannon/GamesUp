package com.gamesUP.gamesUP.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;

@Configuration
public class RecommendationClientConfig {
    @Bean
    public RestClient recommendationRestClient(@Value("${recommendation.api.url}") String recommendationApiUrl) {
        HttpClient httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1) // ← empêche la tentative d'upgrade h2c
                .build();

        return RestClient.builder()
                .baseUrl(recommendationApiUrl)
                .requestFactory(new JdkClientHttpRequestFactory(httpClient))
                .requestInterceptor(new LoggingInterceptor())
                .build();
    }
}
