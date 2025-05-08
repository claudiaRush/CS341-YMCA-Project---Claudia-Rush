/* CONTRIBUTORS: Claudia Rush */
package com.ymca;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
@EnableJpaRepositories(basePackages = "com.ymca.repositories")
@EntityScan(basePackages = "com.ymca.models")

// Main class to run the YMCA application
@SpringBootApplication(scanBasePackages = "com.ymca")
@ComponentScan(basePackages = "com.ymca")
public class YmcaApplication {


	public static void main(String[] args) {
		SpringApplication.run(YmcaApplication.class, args);
	}

}
