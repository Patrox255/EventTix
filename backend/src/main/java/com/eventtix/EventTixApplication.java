package com.eventtix;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class EventTixApplication {

    public static void main(String[] args) {
        SpringApplication.run(EventTixApplication.class, args);
    }

}
