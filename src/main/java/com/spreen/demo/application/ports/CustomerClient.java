package com.spreen.demo.application.ports;

/**
 * Output port for the external customer system (JSONPlaceholder via RestClient).
 */
public interface CustomerClient {

    record CustomerInfo(Long id, String name, String email, String phone) {
    }

    CustomerInfo findById(Long customerId);
}
