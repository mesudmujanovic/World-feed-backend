package com.worldFeedBackend.controller;

import com.worldFeedBackend.dto.VideoProcessingStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Slf4j
@Controller
@RequiredArgsConstructor
public class VideoStatusController {

    private final SimpMessagingTemplate messagingTemplate;

    @KafkaListener(topics = "video-processing-status")
    public void handleStatusUpdate(VideoProcessingStatus status) {
        log.info("Sending WebSocket update for request: {}", status.getRequestId());

        messagingTemplate.convertAndSendToUser(
                status.getRequestId(),
                "/queue/video-status",
                status
        );
    }
}