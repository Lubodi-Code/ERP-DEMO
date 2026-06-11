package com.spreen.demo.application.ports;

/**
 * Output port for storing product images (S3/LocalStack in docker profile, local folder by default).
 */
public interface ImageStorage {

    /**
     * Stores the image and returns its public URL.
     */
    String store(String fileName, byte[] content);
}
