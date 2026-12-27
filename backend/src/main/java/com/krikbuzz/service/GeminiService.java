package com.krikbuzz.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class GeminiService {
    private static final Logger logger = LoggerFactory.getLogger(GeminiService.class);
    private final String apiKey;
    private final String model;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public GeminiService(@Value("${app.gemini.api-key}") String apiKey,
                         @Value("${app.gemini.model}") String model,
                         RestClient.Builder builder, ObjectMapper objectMapper) {
        this.apiKey = apiKey;
        this.model = model;
        this.restClient = builder.baseUrl("https://generativelanguage.googleapis.com").build();
        this.objectMapper = objectMapper;
    }

    public boolean isConfigured() { return !apiKey.isBlank(); }

    public String generate(String prompt) {
        if (!isConfigured()) return null;
        try {
            Map<String, Object> body = Map.of("contents", List.of(Map.of("parts", List.of(Map.of("text", prompt)))));
            String result = restClient.post()
                .uri("/v1beta/models/{model}:generateContent", model)
                .header("x-goog-api-key", apiKey)
                .body(body).retrieve().body(String.class);
            JsonNode root = objectMapper.readTree(result);
            JsonNode text = root.path("candidates").path(0).path("content").path("parts").path(0).path("text");
            return text.isTextual() ? text.asText().trim() : null;
        } catch (RestClientException | java.io.IOException exception) {
            logger.warn("Gemini request failed; using the local fallback: {}", exception.getMessage());
            return null;
        }
    }

    public boolean isAbusive(String text) {
        String answer = generate("Moderate this fan-chat message. Reply only SAFE or BLOCK. " +
            "BLOCK harassment, threats, hate speech, sexual abuse, or slurs. Message: " + text);
        if (answer != null) {
            String decision = answer.trim().toUpperCase();
            if (decision.startsWith("BLOCK")) return true;
            if (decision.startsWith("SAFE")) return false;
            logger.warn("Gemini returned an unclear moderation decision; applying local moderation");
        }
        String original = text.toLowerCase().replaceAll("[^a-z0-9]", "");
        String normalized = text.toLowerCase().replaceAll("(.)\\1+", "$1")
            .replaceAll("[^a-z0-9]+", " ").trim();
        String compact = normalized.replace(" ", "");
        if (List.of("killyourself", "godie", "youareworthless", "racialslur")
                .stream().anyMatch(phrase -> original.contains(phrase) || compact.contains(phrase))) return true;
        return java.util.regex.Pattern.compile("\\b(?:fuck|shit|bitch|asshole)\\b")
            .matcher(normalized).find();
    }

    public String commentary(String prompt, String fallback) {
        String answer = generate(prompt);
        if (answer == null || answer.isBlank()) return fallback;
        String safe = answer.replaceAll("[\\r\\n]+", " ").trim();
        return safe.length() > 280 ? safe.substring(0, 277) + "..." : safe;
    }
}
