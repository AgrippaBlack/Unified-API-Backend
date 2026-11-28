package com.example.UnifiedAPI;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class UnifiedApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(UnifiedApiApplication.class, args);
	}

}
