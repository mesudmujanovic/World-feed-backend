package com.worldFeedBackend.model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "users", uniqueConstraints = {
        @UniqueConstraint(columnNames = "username"),
        @UniqueConstraint(columnNames = "email")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    // Profile info
    private String profilePictureUrl;
    private String displayName;
    private String bio;

    // Location for personalization
    private String city;
    private String country;

    // Storage management (NOVO!)
    private Long storageUsedBytes = 0L;
    private Long storageLimitBytes = 10L * 1024 * 1024 * 1024; // 10GB default

    // Statistics
    private Integer totalVideos = 0;
    private Integer totalViews = 0;
    private Integer totalLikes = 0;
    private Integer totalShares = 0;
    private Integer followersCount = 0;
    private Integer followingCount = 0;

    // Gamification
    private Integer streakCount = 0;
    private String badge;
    private Integer points = 0;

    // Engagement metrics
    private Double averageWatchTime = 0.0;
    private Integer viralVideosCount = 0;

    // Settings
    private boolean isPrivate = false;
    private boolean verified = false;
    private boolean notificationsEnabled = true;

    // Activity tracking (NOVO!)
    private LocalDateTime lastActiveAt;

    // Timestamps
    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    // UserDetails methods
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_USER"));
    }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return true; }
}