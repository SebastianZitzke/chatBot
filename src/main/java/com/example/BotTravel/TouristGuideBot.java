package com.example.BotTravel;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendChatAction;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

@Component
public class TouristGuideBot extends TelegramLongPollingBot {

    private static final Logger log = LoggerFactory.getLogger(TouristGuideBot.class);

    private final String botUsername;
    private final GroqService groqService;

    public TouristGuideBot(@Value("${telegram.bot.token}") String botToken,
                           @Value("${telegram.bot.username}") String botUsername,
                           GroqService groqService) {
        super(botToken);
        this.botUsername = botUsername;
        this.groqService = groqService;
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String userQuery = update.getMessage().getText();
            long chatId = update.getMessage().getChatId();

            if (userQuery.equals("/start")) {
                String welcomeMessage = "¡Hola! 👋 Soy tu guía turístico IA. Dime qué ciudad o país te gustaría visitar y te prepararé una guía rápida.";
                sendText(chatId, welcomeMessage);
                return;
            }

            sendTypingAction(chatId);

            try {
                String responseText = groqService.getTouristInfo(userQuery);
                sendText(chatId, responseText);
            } catch (Exception e) {
                log.error("Error al llamar a Groq o enviar mensaje", e);
                sendText(chatId, "¡Ups! Algo salió mal procesando tu solicitud. Por favor, intenta de nuevo.");
            }
        }
    }

    private void sendText(long chatId, String text) {
        SendMessage message = SendMessage.builder()
                .chatId(String.valueOf(chatId))
                .text(text)
                .build();
        try {
            execute(message);
        } catch (TelegramApiException e) {
            log.error("Error al enviar mensaje: {}", e.getMessage());
        }
    }

    private void sendTypingAction(long chatId) {
        SendChatAction chatAction = SendChatAction.builder()
                .chatId(String.valueOf(chatId))
                .action("typing")
                .build();
        try {
            execute(chatAction);
        } catch (TelegramApiException e) {
            log.warn("Error al enviar acción 'typing': {}", e.getMessage());
        }
    }

    @Override
    public String getBotUsername() {
        return this.botUsername;
    }
}