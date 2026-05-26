package com.esprit.social;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class EspritSocialApplication {

    public static void main(String[] args) {
        SpringApplication.run(EspritSocialApplication.class, args);
    }
}
