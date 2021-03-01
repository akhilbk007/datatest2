package com.alivecor.service;

import org.modelmapper.ModelMapper;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Clock;

@SpringBootApplication
public class AlivecoreApplication {

    public static void main(String[] args) {
        SpringApplication.run(AlivecoreApplication.class, args);
    }

    @Bean
    public WebClient.Builder getWebClientBuilder() {
        return WebClient.builder();
    }

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }


    @Bean
    public ModelMapper modelMapper() {
        return new ModelMapper();
    }
}
