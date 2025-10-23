package com.emart.dto;

import jakarta.validation.constraints.NotBlank;

public class ChatRequest {
    @NotBlank
    private String message;
    
    private boolean isVoiceInput = false;

    // Constructors
    public ChatRequest() {}

    public ChatRequest(String message, boolean isVoiceInput) {
        this.message = message;
        this.isVoiceInput = isVoiceInput;
    }

    // Getters and Setters
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public boolean isVoiceInput() { return isVoiceInput; }
    public void setVoiceInput(boolean voiceInput) { isVoiceInput = voiceInput; }
}