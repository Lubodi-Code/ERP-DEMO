package com.spreen.demo.infrastructure.rest;

import com.spreen.demo.application.ports.CustomerClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.NoSuchElementException;

/**
 * RestClient adapter for the external customer system (JSONPlaceholder).
 */
@Slf4j
@Component
public class JsonPlaceholderCustomerClient implements CustomerClient {

    private record UserResponse(Long id, String name, String email, String phone) {
    }

    private final RestClient restClient;

    public JsonPlaceholderCustomerClient(
            @Value("${app.customers.base-url:https://jsonplaceholder.typicode.com}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    @Override
    public CustomerInfo findById(Long customerId) {
        log.info("[REST CLIENT] fetching customer {} from external system", customerId);
        UserResponse user = restClient.get()
                .uri("/users/{id}", customerId)
                .retrieve()
                .body(UserResponse.class);

        if (user == null || user.id() == null) {
            throw new NoSuchElementException("Customer not found with id: " + customerId);
        }
        return new CustomerInfo(user.id(), user.name(), user.email(), user.phone());
    }
}
