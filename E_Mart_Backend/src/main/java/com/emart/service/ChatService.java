package com.emart.service;

import com.emart.model.ChatMessage;
import com.emart.model.BotAnalytics;
import com.emart.model.User;
import com.emart.repository.ChatMessageRepository;
import com.emart.repository.BotAnalyticsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ChatService {

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private BotAnalyticsRepository botAnalyticsRepository;

    public void saveChatMessage(User user, String message, String response) {
        chatMessageRepository.save(new ChatMessage(user, message, response));
    }

    public void saveBotAnalytics(String commandType, String userRole) {
        botAnalyticsRepository.save(new BotAnalytics(commandType, userRole));
    }

    public List<ChatMessage> getChatHistory(User user) {
        return chatMessageRepository.findByUserOrderByTimestampDesc(user);
    }
}