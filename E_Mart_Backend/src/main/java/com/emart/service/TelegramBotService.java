package com.emart.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.HashMap;
import java.util.Map;

@Service
public class TelegramBotService {

    @Value("${telegram.bot.token}")
    private String botToken;

    private final RestTemplate restTemplate = new RestTemplate();
    private final String TELEGRAM_API_URL = "https://api.telegram.org/bot";

    public void sendMessage(String chatId, String message) {
        try {
            String url = TELEGRAM_API_URL + botToken + "/sendMessage";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("chat_id", chatId);
            requestBody.put("text", message);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
            System.out.println("Message sent to " + chatId + ": " + message);
        } catch (Exception e) {
            System.err.println("Error sending Telegram message: " + e.getMessage());
        }
    }

    public boolean setWebhook(String webhookUrl) {
        try {
            String url = TELEGRAM_API_URL + botToken + "/setWebhook";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("url", webhookUrl);
            requestBody.put("allowed_updates", java.util.Arrays.asList("message", "callback_query"));

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
            ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);
            
            System.out.println("Webhook response: " + response.getBody());
            return response.getBody() != null && (Boolean) response.getBody().get("ok");
        } catch (Exception e) {
            System.err.println("Error setting webhook: " + e.getMessage());
            return false;
        }
    }
    
    public Map<String, Object> getWebhookInfo() {
        try {
            String url = TELEGRAM_API_URL + botToken + "/getWebhookInfo";
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            return response.getBody();
        } catch (Exception e) {
            System.err.println("Error getting webhook info: " + e.getMessage());
            return Map.of("error", e.getMessage());
        }
    }
    
    public void deleteWebhook() {
        try {
            String url = TELEGRAM_API_URL + botToken + "/deleteWebhook";
            restTemplate.postForEntity(url, null, String.class);
            System.out.println("Webhook deleted successfully");
        } catch (Exception e) {
            System.err.println("Error deleting webhook: " + e.getMessage());
        }
    }
    
    public String handleCallback(String data, String chatId) {
        switch (data) {
            case "view_products":
                return "🛒 Browse our products:\n\n• Electronics - Latest gadgets\n• Clothing - Fashion trends\n• Books - Best sellers\n• Home & Garden - Decor items\n\nVisit: http://localhost:4200/customer/products";
            case "check_orders":
                return "📦 Your recent orders:\n\nLogin to view detailed order history:\nhttp://localhost:4200/customer/orders";
            case "contact_support":
                return "🎧 Support Options:\n\n• Live Chat on website\n• Create support ticket\n• Email: support@smartecommerce.com\n\nVisit: http://localhost:4200/customer/tickets";
            default:
                return "Thank you for your selection!";
        }
    }

    public String processCommand(String command, String chatId) {
        String lowerCommand = command.toLowerCase().trim();
        System.out.println("Processing command: " + lowerCommand + " from chat: " + chatId);
        
        if (lowerCommand.startsWith("/")) {
            switch (lowerCommand) {
                case "/start":
                    return "🛍️ Welcome to Smart E-Commerce!\n\nI'm your shopping assistant. How can I help you today?\n\nUse /help to see all available commands.";
                case "/help":
                    return "📋 Available commands:\n\n/start - Start conversation\n/help - Show this help\n/products - View our products\n/orders - Check your orders\n/support - Contact support\n\nJust type any command to get started!";
                case "/products":
                    return "🛒 Our Product Categories:\n\n• Electronics - Latest gadgets and tech\n• Clothing - Fashion and apparel\n• Books - Best sellers and classics\n• Home & Garden - Decor and essentials\n\n📱 Visit our website: http://localhost:4200/customer/products\n\n💡 Tip: Register as a customer to browse and purchase products!";
                case "/orders":
                    return "📦 Order Management:\n\n🔍 To check your orders:\n1. Visit: http://localhost:4200/customer/orders\n2. Login to your customer account\n3. View order history and status\n\n📋 Order Status Options:\n• Pending - Being processed\n• Shipped - On the way\n• Delivered - Completed\n\n💬 Need help? Use /support command";
                case "/support":
                    return "🎧 Customer Support Center:\n\n🆘 Get Help:\n• Create ticket: http://localhost:4200/customer/tickets\n• Live chat on website\n• Email: support@smartecommerce.com\n\n⏰ Support Hours: 24/7\n\n🎯 Common Issues:\n• Order tracking\n• Payment problems\n• Product questions\n• Account issues\n\n💡 Tip: Describe your issue clearly for faster resolution!";
                default:
                    return "❓ I didn't understand that command.\n\nType /help to see all available commands.";
            }
        } else {
            return "💬 Thank you for your message!\n\nFor specific assistance, please use our commands:\n• /help - See all commands\n• /products - Browse products\n• /support - Get help\n\nOr visit our website: http://localhost:4200";
        }
    }
    
    public void startPolling() {
        new Thread(() -> {
            long offset = 0;
            while (true) {
                try {
                    String url = TELEGRAM_API_URL + botToken + "/getUpdates?offset=" + offset + "&timeout=30";
                    ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
                    
                    if (response.getBody() != null && (Boolean) response.getBody().get("ok")) {
                        java.util.List<Map<String, Object>> updates = (java.util.List<Map<String, Object>>) response.getBody().get("result");
                        
                        for (Map<String, Object> update : updates) {
                            offset = ((Number) update.get("update_id")).longValue() + 1;
                            
                            if (update.containsKey("message")) {
                                Map<String, Object> message = (Map<String, Object>) update.get("message");
                                Map<String, Object> chat = (Map<String, Object>) message.get("chat");
                                String chatId = chat.get("id").toString();
                                String text = (String) message.get("text");
                                
                                if (text != null) {
                                    String botResponse = processCommand(text, chatId);
                                    if (botResponse != null) {
                                        sendMessage(chatId, botResponse);
                                    }
                                }
                            }
                        }
                    }
                    Thread.sleep(1000);
                } catch (Exception e) {
                    if (e.getMessage().contains("409") && e.getMessage().contains("webhook")) {
                        System.err.println("Webhook is active. Stopping polling. Use Bot Manager to delete webhook.");
                        break;
                    }
                    System.err.println("Polling error: " + e.getMessage());
                    try {
                        Thread.sleep(5000);
                    } catch (InterruptedException ie) {
                        break;
                    }
                }
            }
        }).start();
    }
    
    public void sendInlineKeyboard(String chatId, String text, java.util.List<java.util.List<Map<String, String>>> keyboard) {
        try {
            String url = TELEGRAM_API_URL + botToken + "/sendMessage";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("chat_id", chatId);
            requestBody.put("text", text);
            requestBody.put("reply_markup", Map.of("inline_keyboard", keyboard));

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
            restTemplate.postForEntity(url, request, String.class);
        } catch (Exception e) {
            System.err.println("Error sending inline keyboard: " + e.getMessage());
        }
    }
}