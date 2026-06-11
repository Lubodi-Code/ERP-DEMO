package com.spreen.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SpreenDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpreenDemoApplication.class, args);
    }
}
