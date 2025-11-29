package com.worldFeedBackend.dto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VideoReadyNotification {
    private Long videoId;
    private Long userId;
    private String city;
    private String country;
    private boolean isPublic;
    private LocalDateTime readyAt;
}
