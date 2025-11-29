package com.worldFeedBackend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VideoUploadResponse {
    private Long videoId;
    private String status;  // "UPLOADED", "PROCESSING", "ERROR"
    private String message;
    private String requestId; // Za praćenje kroz Kafka
}