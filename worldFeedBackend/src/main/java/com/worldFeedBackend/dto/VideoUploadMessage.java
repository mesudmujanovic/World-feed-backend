package com.worldFeedBackend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VideoUploadMessage {
    private Long videoId;
    private String videoUrl;
    private Double latitude;
    private Double longitude;
    private Long userId;
    private LocalDateTime uploadedAt;
}
