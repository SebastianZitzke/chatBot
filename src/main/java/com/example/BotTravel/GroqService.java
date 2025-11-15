package com.example.BotTravel;

import com.example.BotTravel.dto.GroqRequest;
import com.example.BotTravel.dto.GroqResponse;
import com.example.BotTravel.dto.Message;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;

@Slf4j
@Service
public class GroqService {

    private final RestTemplate restTemplate;
    private final String groqApiKey;
    private final String groqApiUrl;

    public GroqService(RestTemplate restTemplate,
                       @Value("${groq.api.key}") String groqApiKey,
                       @Value("${groq.api.url}") String groqApiUrl) {
        this.restTemplate = restTemplate;
        this.groqApiKey = groqApiKey;
        this.groqApiUrl = groqApiUrl;
    }

    /**
     * Llama a la API de Groq para obtener información turística.
     */
    public String getTouristInfo(String destination) {
        log.info("Llamando a Groq para destino: {}", destination);

        // 1. Crear el "Prompt" del sistema y del usuario
        String systemPrompt = """
                Eres un asistente de viajes experto y amigable llamado 'GroqGuide'.
                Tu objetivo es dar guías de viaje concisas y útiles.
                Responde siempre en español.
                """;

        String userPrompt = """
                Prepara una guía de viaje para: %s.
                
                Incluye los siguientes puntos:
                1.  **Lugares Imperdibles:** (Menciona 3-4 lugares clave).
                2.  **Sugerencias de Alojamiento:** (Menciona 2-3 tipos de hoteles o áreas populares. Aclara que no puedes dar precios en vivo).
                3.  **Tips de Costos:** (Da un rango general, ej: "es una ciudad cara", "es económica", "una comida promedio cuesta X").
                
                Usa un tono amigable y cercano.
                """.formatted(destination);

        // 2. Configurar la llamada a la API
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(groqApiKey); // Aquí se usa la clave de forma segura

        // 3. Crear el cuerpo de la solicitud usando nuestros DTOs
        GroqRequest requestBody = new GroqRequest(
                "llama3-8b-8192", // Modelo rápido
                0.7, // Creatividad
                1024, // Máx tokens de respuesta
                null, // No parar
                false, // No streaming
                java.util.List.of(
                        new Message("system", systemPrompt),
                        new Message("user", userPrompt)
                )
        );

        HttpEntity<GroqRequest> requestEntity = new HttpEntity<>(requestBody, headers);

        // 4. Llamar a la API y obtener la respuesta
        try {
            GroqResponse response = restTemplate.postForObject(groqApiUrl, requestEntity, GroqResponse.class);

            if (response != null && !response.choices().isEmpty()) {
                String content = response.choices().get(0).message().content();
                log.info("Respuesta de Groq recibida exitosamente.");
                return content;
            } else {
                log.warn("Respuesta de Groq vacía o nula.");
                return "No pude encontrar información sobre ese destino.";
            }

        } catch (Exception e) {
            log.error("Error al comunicarse con Groq", e);
            // No expongas detalles del error al usuario
            throw new RuntimeException("Error al comunicarse con el servicio de IA");
        }
    }
}