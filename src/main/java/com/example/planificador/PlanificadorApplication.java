package com.example.planificador;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class PlanificadorApplication {

	public static void main(String[] args) {
		SpringApplication.run(PlanificadorApplication.class, args);
	}

}
