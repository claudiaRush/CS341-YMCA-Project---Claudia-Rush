package com.ymca;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
@EnableJpaRepositories(basePackages = "com.ymca.repositories")
@EntityScan(basePackages = "com.ymca.models")


@SpringBootApplication(scanBasePackages = "com.ymca")
public class YmcaApplication {

// Test
	public static void main(String[] args) {
		SpringApplication.run(YmcaApplication.class, args);
	}

}
