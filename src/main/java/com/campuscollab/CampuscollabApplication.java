package com.campuscollab;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.campuscollab")
@EnableJpaRepositories(basePackages = "com.campuscollab.repository")
public class CampuscollabApplication {

	public static void main(String[] args) {
		SpringApplication.run(CampuscollabApplication.class, args);
	}

}

// Made with Bob
