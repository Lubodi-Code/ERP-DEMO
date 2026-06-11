package com.spreen.demo.infrastructure.ai;

import com.spreen.demo.application.ports.AiDescriptionService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Default AI adapter: returns a template-based description without calling any LLM.
 * Activate profile "ollama" or "gemini" for real model integrations.
 */
@Component
@Profile("!ollama & !gemini")
public class FakeAiDescriptionService implements AiDescriptionService {

    @Override
    public String generateDescription(String productName, String category) {
        return "Descubre %s, una excelente opcion en la categoria %s. Calidad garantizada y el mejor precio del mercado. (descripcion generada en modo demo, sin LLM)"
                .formatted(productName, category);
    }
}
