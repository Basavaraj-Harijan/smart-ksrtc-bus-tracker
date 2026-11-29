package com.basu.smart_ksrtc;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SmartKsrtcApplication {
    public static void main(String[] args) {
        SpringApplication.run(SmartKsrtcApplication.class, args);
    }
}