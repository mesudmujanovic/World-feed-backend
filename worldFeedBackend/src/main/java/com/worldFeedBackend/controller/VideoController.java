package com.worldFeedBackend.controller;

import com.worldFeedBackend.dto.VideoUploadRequest;
import com.worldFeedBackend.dto.VideoUploadResponse;
import com.worldFeedBackend.service.VideoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/videos")
@RequiredArgsConstructor
public class VideoController {

    private final VideoService videoService;

    @PostMapping("/upload")
    public ResponseEntity<VideoUploadResponse> uploadVideo(@RequestBody VideoUploadRequest request) {
        // ✅ Sada userId dolazi iz JSON-a
        VideoUploadResponse response = videoService.uploadVideo(request, request.getUserId());
        return ResponseEntity.ok(response);
    }

    // ✅ Dodaj i test endpoint za proveru da li controller radi
    @GetMapping("/test")
    public ResponseEntity<String> test() {
        return ResponseEntity.ok("Video controller radi! 🎉");
    }
}