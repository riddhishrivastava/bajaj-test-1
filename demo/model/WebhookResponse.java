package com.example.demo.model;

import lombok.Data;

@Data
public class WebhookResponse {
    private String webhookURL;
    private String accessToken;
}