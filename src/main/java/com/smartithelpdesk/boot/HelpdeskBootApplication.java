package com.smartithelpdesk.boot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class HelpdeskBootApplication {

	public static void main(String[] args) {
		// Spring is package se controller, service aur repository load karta hai.
		SpringApplication.run(HelpdeskBootApplication.class, args);
	}
}