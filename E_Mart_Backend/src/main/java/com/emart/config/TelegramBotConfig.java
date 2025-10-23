package com.emart.config;

import com.emart.service.TelegramBotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.util.Map;

@Component
public class TelegramBotConfig implements CommandLineRunner {

    @Autowired
    private TelegramBotService telegramBotService;

    @Override
    public void run(String... args) throws Exception {
        try {
            // Always delete webhook first to ensure polling works
            System.out.println("Deleting any existing webhook...");
            telegramBotService.deleteWebhook();
            Thread.sleep(2000); // Wait for webhook deletion
            
            System.out.println("Starting Telegram Bot polling...");
            telegramBotService.startPolling();
            System.out.println("Telegram Bot is now active and listening for messages!");
        } catch (Exception e) {
            System.err.println("Error starting bot: " + e.getMessage());
        }
    }
}