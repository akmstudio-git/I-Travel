package com.islandtrails;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class IslandTrailsApplication {

    public static void main(String[] args) {
        SpringApplication.run(IslandTrailsApplication.class, args);
    }
}
