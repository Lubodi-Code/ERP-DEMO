package com.spreen.demo.api;

import com.spreen.demo.application.services.VerificationTokenService;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Demo of the token-by-mail flow: request a token, "receive" it by mail (logged)
 * and verify it. The token is also returned in the response for demo convenience.
 */
@RestController
@RequestMapping("/api/auth/tokens")
@RequiredArgsConstructor
public class AuthTokenController {

    private final VerificationTokenService tokenService;

    public record TokenRequest(@NotBlank String email) {
    }

    @PostMapping
    public Map<String, String> requestToken(@RequestBody TokenRequest request) {
        String token = tokenService.requestToken(request.email());
        return Map.of(
                "message", "Token enviado por correo (revisa los logs en modo demo)",
                "token", token);
    }

    @GetMapping("/verify")
    public Map<String, Object> verify(@RequestParam String token) {
        boolean valid = tokenService.verify(token);
        return Map.of("valid", valid);
    }
}
