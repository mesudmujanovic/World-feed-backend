package com.worldFeedBackend.service;

import com.worldFeedBackend.dto.VideoUploadRequest;
import com.worldFeedBackend.dto.VideoUploadResponse;
import com.worldFeedBackend.model.User;
import com.worldFeedBackend.model.Video;
import com.worldFeedBackend.model.ModerationStatus;
import com.worldFeedBackend.repository.UserRepository;
import com.worldFeedBackend.repository.VideoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
@Slf4j
@RequiredArgsConstructor
public class VideoService {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final VideoRepository videoRepository;
    private final GeometryFactory geometryFactory;
    private final UserRepository userRepository;

    @Async
    public CompletableFuture<VideoUploadResponse> uploadVideoAsync(VideoUploadRequest request, Long userId) {
        try {
            VideoUploadResponse response = uploadVideo(request, userId);
            return CompletableFuture.completedFuture(response);
        } catch (Exception e) {
            return CompletableFuture.failedFuture(e);
        }
    }

    public VideoUploadResponse uploadVideo(VideoUploadRequest request, Long userId) {
        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

            Point location = geometryFactory.createPoint(
                    new Coordinate(request.getLongitude(), request.getLatitude())
            );

            Video video = Video.builder()
                    .videoUrl(request.getVideoUrl())
                    .thumbnailUrl(request.getThumbnailUrl())
                    .duration(request.getDuration())
                    .location(location)
                    .latitude(request.getLatitude())
                    .longitude(request.getLongitude())
                    .city(request.getCity())
                    .country(request.getCountry())
                    .user(user)
                    .caption(request.getCaption())
                    .moderationStatus(ModerationStatus.PROCESSING)
                    .build();

            Video savedVideo = videoRepository.save(video);

            String requestId = UUID.randomUUID().toString();

            VideoUploadRequest kafkaMessage = new VideoUploadRequest(
                    requestId, userId, savedVideo.getId(), request.getVideoUrl(),
                    request.getThumbnailUrl(), request.getDuration(), request.getLatitude(),
                    request.getLongitude(), request.getCity(), request.getCountry(),
                    request.getCaption(), LocalDateTime.now()
            );

            kafkaTemplate.send("video-upload-requests", kafkaMessage);

            return new VideoUploadResponse(
                    savedVideo.getId(), "UPLOADED", "Video je u procesu obrade", requestId
            );

        } catch (Exception e) {
            log.error("Error uploading video: {}", e.getMessage());
            return new VideoUploadResponse(null, "ERROR",
                    "Greška pri uploadu: " + e.getMessage(), null);
        }
    }
}