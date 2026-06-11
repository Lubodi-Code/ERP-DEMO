package com.spreen.demo.application.ports;

import com.spreen.demo.domain.shared.Email;

/**
 * Output port for sending notification emails.
 * Default implementation only logs (demo); swap for SMTP in real environments.
 */
public interface MailService {

    void send(Email to, String subject, String body);
}
