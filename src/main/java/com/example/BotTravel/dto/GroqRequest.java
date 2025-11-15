package com.example.BotTravel.dto;



import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

// Usamos @JsonProperty para asegurar que los nombres coincidan con el JSON de Groq
// (ej. "max_tokens" en lugar de "maxTokens")
public record GroqRequest(
        String model,
        double temperature,
        @JsonProperty("max_tokens") Integer maxTokens,
        String stop,
        boolean stream,
        List<Message> messages
) {}