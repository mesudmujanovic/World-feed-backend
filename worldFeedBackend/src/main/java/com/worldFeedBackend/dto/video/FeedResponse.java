package com.worldFeedBackend.dto.video;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FeedResponse {
    private List<VideoResponse> videos;
    private int currentPage;
    private int totalPages;
    private long totalElements;
    private String nextPageToken;
    private boolean hasMore;

    // Region info
    private String region;
    private String regionName;
    private Integer videosInRegion;

    // Personalizacija
    private String feedType; // "NEARBY", "TRENDING", "FOLLOWING", "GLOBAL"
    private String algorithmVersion;
}