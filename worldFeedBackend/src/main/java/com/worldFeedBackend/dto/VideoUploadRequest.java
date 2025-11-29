package com.worldFeedBackend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VideoUploadRequest {
    private String requestId;
    private Long userId;
    private Long videoId;  // Dodajemo videoId koji je već kreiran u bazi
    private String videoUrl;
    private String thumbnailUrl;
    private Double duration;
    private Double latitude;
    private Double longitude;
    private String city;
    private String country;
    private String caption;
    private LocalDateTime uploadedAt;
}