package com.trackerapp.service;

import com.trackerapp.ai.AiInsight;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.logging.Logger;

/**
 * Delivers AI-generated alerts to connected clients via WebSocket (STOMP).
 * Clients subscribe to /topic/alerts/{userId} for real-time notifications.
 */
@Service
public class AlertService {

    private static final Logger log = Logger.getLogger(AlertService.class.getName());
    private static final String ALERT_TOPIC = "/topic/alerts";

    private final SimpMessagingTemplate messagingTemplate;

    public AlertService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void sendAlert(AiInsight insight) {
        log.info("Sending alert: [" + insight.severity() + "] " + insight.message());
        messagingTemplate.convertAndSend(ALERT_TOPIC, insight);
    }

    public void sendAlertToUser(String userId, AiInsight insight) {
        log.info("Sending alert to user " + userId + ": [" + insight.severity() + "]");
        messagingTemplate.convertAndSendToUser(userId, "/queue/alerts", insight);
    }
}
