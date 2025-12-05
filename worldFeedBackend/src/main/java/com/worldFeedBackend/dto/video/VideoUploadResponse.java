package com.worldFeedBackend.dto.video;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class VideoUploadResponse {
    private Long videoId;
    private String status; // "PROCESSING", "READY", "FAILED"
    private String message;
    private String fileKey;
    private Integer estimatedReadyInSeconds;
    private LocalDateTime estimatedReadyTime;

    // Za slučaj neuspeha
    private String errorCode;
    private String suggestion;
}
