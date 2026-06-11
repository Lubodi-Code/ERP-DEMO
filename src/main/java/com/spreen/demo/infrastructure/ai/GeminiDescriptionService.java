package com.spreen.demo.infrastructure.ai;

import tools.jackson.databind.JsonNode;
import com.spreen.demo.application.ports.AiDescriptionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

/**
 * Generates product descriptions with the Gemini API (profile "gemini").
 * Demo only: the API key comes from the GEMINI_API_KEY env var / property.
 */
@Slf4j
@Component
@Profile("gemini")
public class GeminiDescriptionService implements AiDescriptionService {

    private final RestClient restClient;
    private final String model;
    private final String apiKey;

    public GeminiDescriptionService(
            @Value("${app.ai.gemini.base-url:https://generativelanguage.googleapis.com}") String baseUrl,
            @Value("${app.ai.gemini.model:gemini-2.0-flash}") String model,
            @Value("${app.ai.gemini.api-key:}") String apiKey) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
        this.model = model;
        this.apiKey = apiKey;
    }

    @Override
    public String generateDescription(String productName, String category) {
        log.info("[AI/GEMINI] generating description with model {}", model);
        JsonNode response = restClient.post()
                .uri("/v1beta/models/{model}:generateContent?key={key}", model, apiKey)
                .body(Map.of("contents", List.of(
                        Map.of("parts", List.of(
                                Map.of("text", buildPrompt(productName, category)))))))
                .retrieve()
                .body(JsonNode.class);

        if (response == null) {
            return "";
        }
        return response.path("candidates").path(0)
                .path("content").path("parts").path(0)
                .path("text").asText("");
    }

    private String buildPrompt(String productName, String category) {
        return "Escribe una descripcion comercial breve (maximo 60 palabras, espanol) para el producto '%s' de la categoria '%s'. Responde solo la descripcion."
                .formatted(productName, category);
    }
}
