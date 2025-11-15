package com.example.BotTravel.dto;



import java.util.List;

// El objeto principal de la respuesta de Groq
public record GroqResponse(
        String id,
        String object,
        long created,
        String model,
        List<Choice> choices,
        Usage usage
) {}