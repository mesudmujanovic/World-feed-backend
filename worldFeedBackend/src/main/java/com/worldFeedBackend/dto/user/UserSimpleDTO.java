package com.worldFeedBackend.dto.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSimpleDTO {
    private Long id;
    private String username;
    private String displayName;
    private String profilePictureUrl;
    private String bio;

    // Location
    private String city;
    private String country;

    // Stats
    private Integer totalVideos;
    private Integer followersCount;
    private Integer followingCount;

    // Verification & badges
    private boolean verified;
    private String badge;

    // Relationship with current user
    private boolean followedByCurrentUser;
    private boolean followingCurrentUser;
    private boolean isCurrentUser;
}
