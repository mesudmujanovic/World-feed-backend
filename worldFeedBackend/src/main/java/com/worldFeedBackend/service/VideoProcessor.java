package com.worldFeedBackend.service;

import com.worldFeedBackend.config.LocalVideoProcessor;
import com.worldFeedBackend.dto.VideoProcessingStatus;
import com.worldFeedBackend.dto.VideoReadyNotification;
import com.worldFeedBackend.dto.VideoUploadRequest;
import com.worldFeedBackend.model.ModerationStatus;
import com.worldFeedBackend.model.ProcessingStatus;
import com.worldFeedBackend.model.Video;
import com.worldFeedBackend.repository.VideoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
@Slf4j
@RequiredArgsConstructor
public class VideoProcessor {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final VideoRepository videoRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final LocalVideoProcessor localVideoProcessor;

    @KafkaListener(topics = "video-upload-requests")
    public void processVideo(VideoUploadRequest request) {
        log.info("Processing video locally: {}", request.getRequestId());

        processVideoAsync(request);
    }

    @Async
    public void processVideoAsync(VideoUploadRequest request) {
        try {
            sendProcessingStatus(request, ProcessingStatus.PROCESSING, 10, "Video preprocessing");

            // 1. Generiši thumbnail lokalno
            if (request.getThumbnailUrl() == null) {
                String thumbnailUrl = localVideoProcessor.generateThumbnail(request.getVideoUrl());
                updateVideoThumbnail(request.getVideoId(), thumbnailUrl);
            }

            sendProcessingStatus(request, ProcessingStatus.PROCESSING, 50, "Video compression");

            // 2. Kompresuj video lokalno
            String compressedUrl = localVideoProcessor.compressVideo(request.getVideoUrl());

            sendProcessingStatus(request, ProcessingStatus.PROCESSING, 80, "Content moderation");

            // 3. Lokalna "AI" moderacija (mock)
            boolean isApproved = moderateContent(compressedUrl);

            // 4. Finalizacija
            if (isApproved) {
                sendProcessingStatus(request, ProcessingStatus.READY, 100, "Video approved and ready");
                updateVideoStatus(request.getVideoId(), ModerationStatus.APPROVED, compressedUrl);
            } else {
                sendProcessingStatus(request, ProcessingStatus.READY, 0, "Video rejected");
                updateVideoStatus(request.getVideoId(), ModerationStatus.REJECTED, compressedUrl);
            }

        } catch (Exception e) {
            log.error("Error processing video {}: {}", request.getRequestId(), e.getMessage());
            sendProcessingStatus(request, ProcessingStatus.FAILED, 0, "Processing error: " + e.getMessage());
        }
    }

    private void sendProcessingStatus(VideoUploadRequest request, ProcessingStatus status,
                                      Integer progress, String message) {
        //  Ovo šalje real-time update korisniku
        VideoProcessingStatus statusUpdate = new VideoProcessingStatus(
                request.getRequestId(),
                request.getVideoId(),
                status,
                message,
                progress,
                LocalDateTime.now()
        );
        kafkaTemplate.send("video-processing-status", statusUpdate);

        // Real-time update preko WebSocket-a
        messagingTemplate.convertAndSend(
                "/topic/video-status/" + request.getRequestId(),
                statusUpdate
        );
    }

    private void updateVideoStatus(Long videoId, ModerationStatus status, String videoUrl) {
        Video video = videoRepository.findById(videoId).orElseThrow();
        video.setModerationStatus(status);
        video.setVideoUrl(videoUrl); // Ažuriraj sa komprimovanim URL-om
        videoRepository.save(video);
    }


    private void updateVideoThumbnail(Long videoId, String thumbnailUrl) {
        Video video = videoRepository.findById(videoId).orElseThrow();
        video.setThumbnailUrl(thumbnailUrl);
        videoRepository.save(video);
    }

    private boolean moderateContent(String videoUrl) {
        // AI moderacija - za sada uvek odobri
        return true;
    }
}