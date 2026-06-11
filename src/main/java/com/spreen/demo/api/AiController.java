package com.spreen.demo.api;

import com.spreen.demo.application.ports.AiDescriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Demo of AI-generated product descriptions.
 * Default: fake template. Profiles "ollama" / "gemini" call real models.
 */
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiDescriptionService aiDescriptionService;

    @GetMapping("/description")
    public Map<String, String> generateDescription(
            @RequestParam String name,
            @RequestParam(defaultValue = "general") String category) {
        return Map.of("description", aiDescriptionService.generateDescription(name, category));
    }
}
