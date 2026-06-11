package com.spreen.demo.application.services;

import com.spreen.demo.application.ports.MailService;
import com.spreen.demo.domain.shared.Email;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Demo token-by-mail flow: generates a verification token, "sends" it by mail
 * (logged by default) and validates it later. In-memory storage on purpose.
 */
@Service
@RequiredArgsConstructor
public class VerificationTokenService {

    private static final Duration TOKEN_TTL = Duration.ofMinutes(15);

    private record TokenEntry(String email, Instant expiresAt) {
    }

    private final MailService mailService;
    private final Map<String, TokenEntry> tokens = new ConcurrentHashMap<>();

    public String requestToken(String emailAddress) {
        Email email = Email.of(emailAddress);
        String token = UUID.randomUUID().toString();
        tokens.put(token, new TokenEntry(email.value(), Instant.now().plus(TOKEN_TTL)));

        mailService.send(email,
                "Tu token de verificacion",
                "Usa este token para verificar tu cuenta: " + token + " (valido 15 minutos)");
        return token;
    }

    public boolean verify(String token) {
        TokenEntry entry = tokens.get(token);
        if (entry == null || Instant.now().isAfter(entry.expiresAt())) {
            return false;
        }
        tokens.remove(token);
        return true;
    }
}
