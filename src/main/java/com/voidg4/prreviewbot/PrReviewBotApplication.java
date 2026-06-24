package com.voidg4.prreviewbot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Main application class for the PR Review Bot.
 * This class serves as the entry point for the Spring Boot application.
 */
@SpringBootApplication
@EnableAsync
public class PrReviewBotApplication {

	public static void main(String[] args) {
		SpringApplication.run(PrReviewBotApplication.class, args);
	}

}
