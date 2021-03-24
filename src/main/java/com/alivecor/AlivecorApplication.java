package com.alivecor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AlivecorApplication {

    public static void main(String[] args) {
        SpringApplication.run(AlivecorApplication.class, args);
    }

//    @Bean
//    public WebClient.Builder getWebClientBuilder() {
//        return WebClient.builder();
//    }

//    @Bean
//    public Clock clock() {
//        return Clock.systemDefaultZone();
//    }
//
//
//    @Bean
//    public ModelMapper modelMapper() {
//        return new ModelMapper();
//    }

//    @PostConstruct
//    public void init()
//    {
//        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"));
//    }
}
