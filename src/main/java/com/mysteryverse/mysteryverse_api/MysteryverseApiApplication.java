package com.mysteryverse.mysteryverse_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@SpringBootApplication
@ComponentScan(basePackages = "com.mysteryverse")
@EnableMongoRepositories(basePackages = "com.mysteryverse.repository")
public class MysteryverseApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(MysteryverseApiApplication.class, args);
    }
}