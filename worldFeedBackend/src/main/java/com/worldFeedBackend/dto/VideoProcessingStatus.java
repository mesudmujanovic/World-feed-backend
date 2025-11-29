package com.worldFeedBackend.dto;
import com.worldFeedBackend.model.ProcessingStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VideoProcessingStatus {
    private String requestId;
    private Long videoId;
    private ProcessingStatus status;
    private String message;
    private Integer progress; // 0-100%
    private LocalDateTime updatedAt;
}