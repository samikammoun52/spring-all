package com.app.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class NotificationClientService {

    @Autowired
    private RestTemplate restTemplate;

    @Value("${notification.base-url:http://localhost:8082}")
    private String baseUrl;

    @Value("${notification.enabled:true}")
    private boolean enabled;

    public void sendNotification(String to, String subject, String text) {
        if (!enabled) return;
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl)
                .path("/api/notifications/send")
                .queryParam("to", to)
                .queryParam("subject", subject)
                .queryParam("text", text)
                .build()
                .toUriString();
        try {
            restTemplate.postForObject(url, null, String.class);
        } catch (Exception ignored) {
            // Swallow exceptions in dev to avoid breaking business flow
        }
    }

    public void sendNotificationToMultiple(String[] to, String subject, String text) {
        if (!enabled) return;
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl)
                .path("/api/notifications/send-multiple")
                .queryParam("to", (Object[]) to)
                .queryParam("subject", subject)
                .queryParam("text", text)
                .build()
                .toUriString();
        try {
            restTemplate.postForObject(url, null, String.class);
        } catch (Exception ignored) {
            // Swallow exceptions in dev to avoid breaking business flow
        }
    }
}