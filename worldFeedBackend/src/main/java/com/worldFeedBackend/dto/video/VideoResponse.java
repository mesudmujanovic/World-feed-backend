package com.worldFeedBackend.dto.video;


import com.worldFeedBackend.dto.user.UserSimpleDTO;
import com.worldFeedBackend.model.ModerationStatus;
import com.worldFeedBackend.model.VideoStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VideoResponse {
    private Long id;

    // CDN URL-ovi (generišu se u servisu)
    private String playbackUrl;
    private String thumbnailUrl;

    // Video metadata
    private Double duration;
    private String caption;
    private String resolution;
    private Long fileSizeBytes;
    private String videoCodec;

    // Location info
    private LocationDTO location;

    // User info
    private UserSimpleDTO user;

    // Engagement metrics
    private Integer viewCount;
    private Integer likeCount;
    private Integer shareCount;
    private Integer commentCount;
    private Integer saveCount;
    private Double watchCompletionRate;

    // Trending
    private boolean trending;
    private Integer trendScore;

    // Status
    private VideoStatus status;
    private ModerationStatus moderationStatus;

    // Za feed algoritam
    private Double distance; // u metrima od viewer-a
    private Double relevanceScore;

    // Timestamps
    private LocalDateTime createdAt;
    private LocalDateTime trendingAt;
    private String timeAgo; // "2 minutes ago", "1 hour ago"

    // Interakcije trenutnog korisnika
    private boolean likedByCurrentUser;
    private boolean savedByCurrentUser;
    private boolean viewedByCurrentUser;
}
