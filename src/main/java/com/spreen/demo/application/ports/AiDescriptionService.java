package com.spreen.demo.application.ports;

/**
 * Output port for AI-generated product descriptions.
 * Implementations: fake (default), Ollama (profile "ollama"), Gemini (profile "gemini").
 */
public interface AiDescriptionService {

    String generateDescription(String productName, String category);
}
