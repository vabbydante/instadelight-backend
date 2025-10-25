package com.vaibhav.instadelight;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableJpaAuditing
@ComponentScan("com.vaibhav")
@EntityScan(basePackages = {"com.vaibhav.model"}) 
@EnableJpaRepositories("com.vaibhav.repository")
public class InstaDelightApplication {

	public static void main(String[] args) {
		SpringApplication.run(InstaDelightApplication.class, args);
	}

}
