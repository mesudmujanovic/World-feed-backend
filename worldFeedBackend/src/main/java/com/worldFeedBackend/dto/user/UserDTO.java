package com.worldFeedBackend.dto.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
    private Long id;
    private String username;
    private String email;
    private String displayName;
    private String profilePictureUrl;
    private String bio;

    // Location
    private String city;
    private String country;

    // Statistics
    private Integer totalVideos;
    private Integer totalViews;
    private Integer totalLikes;
    private Integer totalShares;
    private Integer followersCount;
    private Integer followingCount;

    // Gamification
    private Integer streakCount;
    private String badge;
    private Integer points;

    // Engagement metrics
    private Double averageWatchTime;
    private Integer viralVideosCount;

    // Storage
    private Long storageUsedBytes;
    private Long storageLimitBytes;
    private Double storageUsedPercentage;

    // Settings
    private boolean isPrivate;
    private boolean verified;
    private boolean notificationsEnabled;

    // Activity
    private LocalDateTime lastActiveAt;
    private LocalDateTime createdAt;

    // Current user relationship
    private boolean isCurrentUser;
    private boolean following;
    private boolean followedBy;
}
