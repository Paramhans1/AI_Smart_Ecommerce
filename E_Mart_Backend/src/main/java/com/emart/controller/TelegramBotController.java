package com.emart.controller;

import com.emart.service.TelegramBotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/telegram")
@CrossOrigin(origins = "*")
public class TelegramBotController {

    @Autowired
    private TelegramBotService telegramBotService;

    @PostMapping("/webhook")
    public ResponseEntity<?> handleWebhook(@RequestBody Map<String, Object> update) {
        try {
            System.out.println("Webhook received: " + update);
            
            // Handle regular messages
            Map<String, Object> message = (Map<String, Object>) update.get("message");
            if (message != null) {
                Map<String, Object> chat = (Map<String, Object>) message.get("chat");
                String chatId = chat.get("id").toString();
                String text = (String) message.get("text");
                
                if (text != null) {
                    System.out.println("Processing message: " + text + " from chat: " + chatId);
                    String response = telegramBotService.processCommand(text, chatId);
                    telegramBotService.sendMessage(chatId, response);
                }
            }
            
            // Handle callback queries (inline keyboard responses)
            Map<String, Object> callbackQuery = (Map<String, Object>) update.get("callback_query");
            if (callbackQuery != null) {
                Map<String, Object> chat = (Map<String, Object>) ((Map<String, Object>) callbackQuery.get("message")).get("chat");
                String chatId = chat.get("id").toString();
                String data = (String) callbackQuery.get("data");
                
                String response = telegramBotService.handleCallback(data, chatId);
                telegramBotService.sendMessage(chatId, response);
            }

            return ResponseEntity.ok("OK");
        } catch (Exception e) {
            System.err.println("Webhook error: " + e.getMessage());
            return ResponseEntity.ok("OK"); // Always return OK to Telegram
        }
    }

    @PostMapping("/set-webhook")
    public ResponseEntity<?> setWebhook(@RequestParam String url) {
        try {
            boolean success = telegramBotService.setWebhook(url);
            if (success) {
                return ResponseEntity.ok(Map.of("message", "Webhook set successfully", "url", url));
            } else {
                return ResponseEntity.badRequest().body(Map.of("error", "Failed to set webhook"));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/webhook-info")
    public ResponseEntity<?> getWebhookInfo() {
        return ResponseEntity.ok(telegramBotService.getWebhookInfo());
    }
    
    @DeleteMapping("/webhook")
    public ResponseEntity<?> deleteWebhook() {
        telegramBotService.deleteWebhook();
        return ResponseEntity.ok(Map.of("message", "Webhook deleted successfully"));
    }

    @PostMapping("/send-message")
    public ResponseEntity<?> sendMessage(@RequestParam String chatId, @RequestParam String message) {
        try {
            System.out.println("Sending message to chatId: " + chatId + ", message: " + message);
            telegramBotService.sendMessage(chatId, message);
            return ResponseEntity.ok(Map.of("status", "success", "message", "Message sent successfully"));
        } catch (Exception e) {
            System.err.println("Error in send-message endpoint: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("status", "error", "message", e.getMessage()));
        }
    }
}