package com.emart.dto;

import jakarta.validation.constraints.NotBlank;

public class TicketRequest {
    @NotBlank
    private String subject;

    @NotBlank
    private String description;

    public TicketRequest() {}

    public TicketRequest(String subject, String description) {
        this.subject = subject;
        this.description = description;
    }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}