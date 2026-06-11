package com.spreen.demo.infrastructure.ai;

import com.spreen.demo.application.ports.AiDescriptionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

/**
 * Generates product descriptions with a local Ollama model (profile "ollama").
 * Requires Ollama running on localhost:11434 with the configured model pulled.
 */
@Slf4j
@Component
@Profile("ollama")
public class OllamaDescriptionService implements AiDescriptionService {

    private record OllamaResponse(String response) {
    }

    private final RestClient restClient;
    private final String model;

    public OllamaDescriptionService(
            @Value("${app.ai.ollama.base-url:http://localhost:11434}") String baseUrl,
            @Value("${app.ai.ollama.model:llama3.2}") String model) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
        this.model = model;
    }

    @Override
    public String generateDescription(String productName, String category) {
        log.info("[AI/OLLAMA] generating description with model {}", model);
        OllamaResponse response = restClient.post()
                .uri("/api/generate")
                .body(Map.of(
                        "model", model,
                        "prompt", buildPrompt(productName, category),
                        "stream", false))
                .retrieve()
                .body(OllamaResponse.class);
        return response != null ? response.response() : "";
    }

    private String buildPrompt(String productName, String category) {
        return "Escribe una descripcion comercial breve (maximo 60 palabras, espanol) para el producto '%s' de la categoria '%s'. Responde solo la descripcion."
                .formatted(productName, category);
    }
}
