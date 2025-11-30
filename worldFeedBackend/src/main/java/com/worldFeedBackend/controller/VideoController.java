package com.worldFeedBackend.controller;

import com.worldFeedBackend.config.LocalStorageService;
import com.worldFeedBackend.dto.VideoDto;
import com.worldFeedBackend.dto.VideoUploadRequest;
import com.worldFeedBackend.dto.VideoUploadResponse;
import com.worldFeedBackend.model.Video;
import com.worldFeedBackend.repository.VideoRepository;
import com.worldFeedBackend.service.VideoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.Resource;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/videos")
@RequiredArgsConstructor
public class VideoController {

    private final VideoService videoService;
    private final LocalStorageService localStorageService;
    private final VideoRepository videoRepository;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public CompletableFuture<ResponseEntity<VideoUploadResponse>> uploadVideo(
            @RequestParam("videoFile") MultipartFile videoFile,
            @RequestParam("userId") Long userId,
            @RequestParam("caption") String caption,
            @RequestParam("latitude") Double latitude,
            @RequestParam("longitude") Double longitude,
            @RequestParam(value = "city", required = false) String city,
            @RequestParam(value = "country", required = false) String country) {

        try {
            String videoUrl = localStorageService.storeVideo(videoFile);
            VideoUploadRequest request = new VideoUploadRequest();
            request.setUserId(userId);
            request.setVideoUrl(videoUrl);
            request.setCaption(caption);
            request.setLatitude(latitude);
            request.setLongitude(longitude);
            request.setCity(city);
            request.setCountry(country);
            request.setDuration(0.0);

            return videoService.uploadVideoAsync(request, userId)
                    .thenApply(ResponseEntity::ok)
                    .exceptionally(e -> ResponseEntity.status(500).body(
                            new VideoUploadResponse(null, "ERROR", "Upload failed: " + e.getMessage(), null)
                    ));

        } catch (Exception e) {
            log.error("Upload failed: {}", e.getMessage());
            return CompletableFuture.completedFuture(ResponseEntity.status(500).body(
                    new VideoUploadResponse(null, "ERROR", "Upload failed: " + e.getMessage(), null)
            ));
        }
    }

    @GetMapping("/{videoId}/stream")
    public ResponseEntity<Resource> streamVideoFromDb(@PathVariable Long videoId) {
        try {
            Video video = videoRepository.findById(videoId)
                    .orElseThrow(() -> new RuntimeException("Video not found with id: " + videoId));

            String videoUrl = video.getVideoUrl();
            log.info("Streaming video {} from URL: {}", videoId, videoUrl);

            String filename = extractFilenameFromUrl(videoUrl);

            return streamVideoFile(filename);

        } catch (Exception e) {
            log.error("Error streaming video {}: {}", videoId, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping
    public ResponseEntity<List<VideoDto>> getAllVideos() {
        try {
            List<Video> videos = videoRepository.findAll();
            List<VideoDto> videoDTOs = videos.stream()
                    .map(VideoDto::fromEntity)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(videoDTOs);
        } catch (Exception e) {
            log.error("Error getting all videos: {}", e.getMessage());
            return ResponseEntity.status(500).body(Collections.emptyList());
        }
    }

    @GetMapping("/{videoId}")
    public ResponseEntity<VideoDto> getVideoMetadata(@PathVariable Long videoId) {
        try {
            Video video = videoRepository.findById(videoId)
                    .orElseThrow(() -> new RuntimeException("Video not found with id: " + videoId));

            VideoDto videoDTO = VideoDto.fromEntity(video);
            return ResponseEntity.ok(videoDTO);

        } catch (Exception e) {
            log.error("Error getting video {}: {}", videoId, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    private String extractFilenameFromUrl(String videoUrl) {
        return videoUrl.substring(videoUrl.lastIndexOf("/") + 1);
    }

    private ResponseEntity<Resource> streamVideoFile(String filename) {
        try {
            String uploadDir = "C:/Users/mesud/Desktop/World-feed-backend/worldFeedBackend/uploads/videos/";
            Path filePath = Paths.get(uploadDir).resolve(filename);
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists() && resource.isReadable()) {
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType("video/mp4"))
                        .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                        .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

}