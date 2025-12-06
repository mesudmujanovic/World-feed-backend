package com.worldFeedBackend.controller;

import com.worldFeedBackend.dto.api.ApiResponse;
import com.worldFeedBackend.dto.like.LikeCountResponse;
import com.worldFeedBackend.dto.like.LikeResponse;
import com.worldFeedBackend.model.User;
import com.worldFeedBackend.service.LikeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/videos")
@RequiredArgsConstructor
public class LikeController {

    private final LikeService likeService;

    @PostMapping("/{videoId}/like")
    public ResponseEntity<ApiResponse<LikeResponse>> toggleLike(
            @PathVariable Long videoId,
            @AuthenticationPrincipal User user) {
        // @AuthenticationPrincipal - Spring Security automatski ubaci ulogovanog user-a

        // VALIDACIJA
        if (videoId == null || videoId <= 0) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Invalid video ID"));
        }

        // POZIV SERVISA
        LikeResponse response = likeService.toggleLike(videoId, user.getId());

        // ODGOVOR
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{videoId}/likes")
    public ResponseEntity<ApiResponse<LikeCountResponse>> getLikeCount(
            @PathVariable Long videoId) {

        Integer count = likeService.getLikeCount(videoId);

        return ResponseEntity.ok(ApiResponse.success(
                LikeCountResponse.builder()
                        .videoId(videoId)
                        .likeCount(count)
                        .build()
        ));
    }
}
