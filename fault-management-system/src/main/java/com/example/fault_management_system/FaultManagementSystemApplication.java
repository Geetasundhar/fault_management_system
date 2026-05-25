package com.example.fault_management_system;

import org.springframework.boot.SpringApplication;
import org.springframework.kafka.annotation.EnableKafka;

import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@EnableKafka
public class FaultManagementSystemApplication {

	public static void main(String[] args) {
		SpringApplication.run(FaultManagementSystemApplication.class, args);
	}

}
