package com.gamesUP.gamesUP.config;

import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpResponse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class LoggingInterceptor implements ClientHttpRequestInterceptor {
    private static final Logger log = LoggerFactory.getLogger(LoggingInterceptor.class);

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution) throws IOException {
        log.info("=== Requête sortante ===");
        log.info("URI: {}", request.getURI());
        log.info("Méthode: {}", request.getMethod());
        log.info("Content-Type: {}", request.getHeaders().getContentType());
        log.info("Body ({} octets): {}", body.length, new String(body, StandardCharsets.UTF_8));
        log.info("========================");

        ClientHttpResponse response = execution.execute(request, body);

        log.info("=== Réponse reçue ===");
        log.info("Status: {}", response.getStatusCode());
        log.info("=====================");

        return response;
    }
}
