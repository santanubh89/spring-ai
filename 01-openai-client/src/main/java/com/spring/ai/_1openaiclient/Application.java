package com.spring.ai._1openaiclient;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.SpringBootVersion;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class Application {

    private static final Logger log = LoggerFactory.getLogger(Application.class);

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    @Bean
    public CommandLineRunner runner() {
        return args -> {
            String springBootVersion = SpringBootVersion.getVersion();
            String aiVersion = ChatModel.class.getPackage().getImplementationVersion();
            log.info("Spring Boot Version: {}", springBootVersion);
            log.info("Spring Boot Implementation: {}", aiVersion);
        };
    }

}
