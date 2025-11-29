package com.worldFeedBackend.service;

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
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
@Slf4j
@RequiredArgsConstructor
public class VideoProcessor {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final VideoRepository videoRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @KafkaListener(topics = "video-upload-requests")
    public void processVideo(VideoUploadRequest request) {
        log.info("Processing video: {}", request.getRequestId());

        try {
            // 1. Ažuriraj status → PROCESSING
            sendProcessingStatus(request, ProcessingStatus.PROCESSING, 10, "Video preprocessing");

            // 2. Generiši thumbnail (ako nije dostavljen)
            if (request.getThumbnailUrl() == null) {
                String thumbnailUrl = generateThumbnail(request.getVideoUrl());
                // Ažuriraj video sa thumbnail URL
                updateVideoThumbnail(request.getVideoId(), thumbnailUrl);
            }

            // 3. Kompresija videa
            sendProcessingStatus(request, ProcessingStatus.PROCESSING, 50, "Video compression");
            String compressedUrl = compressVideo(request.getVideoUrl());

            // 4. AI Moderacija
            sendProcessingStatus(request, ProcessingStatus.PROCESSING, 80, "Content moderation");
            boolean isApproved = moderateContent(compressedUrl);

            // 5. Video READY!
            if (isApproved) {
                sendProcessingStatus(request, ProcessingStatus.READY, 100, "Video approved and ready");

                // Ažuriraj video status u bazi
                Video video = videoRepository.findById(request.getVideoId()).orElseThrow();
                video.setModerationStatus(ModerationStatus.APPROVED);
                videoRepository.save(video);

                // Pošalji notifikaciju
                VideoReadyNotification notification = new VideoReadyNotification(
                        request.getVideoId(),
                        request.getUserId(),
                        request.getCity(),
                        request.getCountry(),
                        true,
                        LocalDateTime.now()
                );
                kafkaTemplate.send("video-ready-notifications", notification);

            } else {
                sendProcessingStatus(request, ProcessingStatus.READY, 0, "Video rejected by moderation");

                Video video = videoRepository.findById(request.getVideoId()).orElseThrow();
                video.setModerationStatus(ModerationStatus.REJECTED);
                videoRepository.save(video);
            }

        } catch (Exception e) {
            log.error("Error processing video {}: {}", request.getRequestId(), e.getMessage());
            sendProcessingStatus(request, ProcessingStatus.FAILED, 0, "Processing error: " + e.getMessage());
        }
    }

    private void sendProcessingStatus(VideoUploadRequest request, ProcessingStatus status,
                                      Integer progress, String message) {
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

    // TODO: Implementiraj ove metode
    private String generateThumbnail(String videoUrl) {
        // Generiši thumbnail iz videa
        return videoUrl + "-thumbnail.jpg";
    }

    private void updateVideoThumbnail(Long videoId, String thumbnailUrl) {
        Video video = videoRepository.findById(videoId).orElseThrow();
        video.setThumbnailUrl(thumbnailUrl);
        videoRepository.save(video);
    }

    private String compressVideo(String videoUrl) {
        // Kompresuj video
        return videoUrl + "-compressed.mp4";
    }

    private boolean moderateContent(String videoUrl) {
        // AI moderacija - za sada uvek odobri
        return true;
    }
}