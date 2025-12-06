package com.worldFeedBackend.dto.like;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LikeCountResponse {
    private Long videoId;       // ID videa
    private Integer likeCount;  // koliko ima lajkova
}