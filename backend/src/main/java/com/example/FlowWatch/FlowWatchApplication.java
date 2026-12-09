package com.example.FlowWatch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class FlowWatchApplication {

	public static void main(String[] args) {
		SpringApplication.run(FlowWatchApplication.class, args);
	}

}
