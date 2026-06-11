package com.spreen.demo.infrastructure.mail;

import com.spreen.demo.application.ports.MailService;
import com.spreen.demo.domain.shared.Email;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Demo mail adapter: logs the email instead of sending it.
 * Swap for a JavaMailSender/SMTP implementation in real environments.
 */
@Slf4j
@Component
public class LoggingMailService implements MailService {

    @Override
    public void send(Email to, String subject, String body) {
        log.info("""
                [MAIL - DEMO]
                To:      {}
                Subject: {}
                Body:    {}""", to.value(), subject, body);
    }
}
