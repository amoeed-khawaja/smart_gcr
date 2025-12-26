package com.smartgrc.backend.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SmartGrcBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(SmartGrcBackendApplication.class, args);
	}

}
