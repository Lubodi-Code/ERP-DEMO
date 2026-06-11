package com.spreen.demo.infrastructure.storage;

import com.spreen.demo.application.ports.ImageStorage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Default storage: writes images to ./uploads. Active when the docker profile is OFF.
 */
@Slf4j
@Component
@Profile("!docker")
public class LocalImageStorage implements ImageStorage {

    private static final Path UPLOADS_DIR = Path.of("uploads");

    @Override
    public String store(String fileName, byte[] content) {
        try {
            Files.createDirectories(UPLOADS_DIR);
            Path target = UPLOADS_DIR.resolve(fileName);
            Files.write(target, content);
            log.info("[STORAGE] image stored locally at {}", target.toAbsolutePath());
            return "file:///" + target.toAbsolutePath().toString().replace('\\', '/');
        } catch (IOException e) {
            throw new UncheckedIOException("Could not store image " + fileName, e);
        }
    }
}
