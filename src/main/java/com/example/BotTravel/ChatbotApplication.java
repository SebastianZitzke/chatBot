package com.example.BotTravel;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
public class ChatbotApplication {

	public static void main(String[] args) {
		SpringApplication.run(ChatbotApplication.class, args);
	}

	/**
	 * Crea un Bean de RestTemplate para que esté disponible
	 * en toda la aplicación (ej. para ser inyectado en GroqService).
	 */
	@Bean
	public RestTemplate restTemplate() {
		return new RestTemplate();
	}
}