package com.spreen.demo.api;

import com.spreen.demo.application.ports.CustomerClient;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Demo of consuming an external API with RestClient (JSONPlaceholder).
 */
@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerClient customerClient;

    @GetMapping("/{id}")
    public CustomerClient.CustomerInfo findById(@PathVariable Long id) {
        return customerClient.findById(id);
    }
}
