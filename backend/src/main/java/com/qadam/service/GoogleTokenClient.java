package com.qadam.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Component;

/** Asks Google whether a sign-in token is genuine (Google checks the signature) and returns its data. */
@Component
public class GoogleTokenClient {

    private static final String TOKEN_INFO = "https://oauth2.googleapis.com/tokeninfo?id_token=";

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private final ObjectMapper mapper;

    public GoogleTokenClient(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    /** All values as text, or null when Google says the token is not valid or cannot be reached. */
    public Map<String, String> fetchClaims(String idToken) {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(TOKEN_INFO + URLEncoder.encode(idToken, StandardCharsets.UTF_8)))
                    .timeout(Duration.ofSeconds(5)).GET().build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                return null;
            }
            Map<String, Object> raw = mapper.readValue(response.body(), new TypeReference<Map<String, Object>>() { });
            Map<String, String> claims = new HashMap<>();
            raw.forEach((k, v) -> {
                if (v != null) {
                    claims.put(k, v.toString());
                }
            });
            return claims;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        } catch (IOException | IllegalArgumentException e) {
            return null;
        }
    }
}
