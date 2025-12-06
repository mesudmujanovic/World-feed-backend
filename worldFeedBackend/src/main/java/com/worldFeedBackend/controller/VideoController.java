package com.worldFeedBackend.controller;

import com.worldFeedBackend.model.User;
import com.worldFeedBackend.model.Video;
import com.worldFeedBackend.service.VideoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/videos")
@RequiredArgsConstructor
public class VideoController {
    private final VideoService videoService;

    @PostMapping
    public ResponseEntity<Map<String, Object>> createVideo(
            @RequestBody Map<String, Object> request) {

        Video video = videoService.createVideo(request);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Video created",
                "videoId", video.getId(),
                "status", video.getStatus().name(),
                "createdAt", video.getCreatedAt(),
                "storageKey", video.getStorageKey()
        ));
    }
}