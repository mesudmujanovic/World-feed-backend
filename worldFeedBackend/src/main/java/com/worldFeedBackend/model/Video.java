package com.worldFeedBackend.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.locationtech.jts.geom.Point;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Table(name = "videos")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Video {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Content
    @Column(nullable = false)
    private String videoUrl;
    private String thumbnailUrl;

    @Column(nullable = false)
    private Double duration; // 5-10 sekundi

    // 🗺️ LOCATION - OVO JE SRŽ WORLD FEED!
    @Column(columnDefinition = "GEOMETRY(Point, 4326)", nullable = false)
    private Point location;
    private String address;
    private String city;
    private String country;

    // Metadata
    private String caption;
    private String[] hashtags;

    // 🎯 VIRAL METRICS - PRAĆENJE ŠIRENJA!
    private Integer viewCount = 0;
    private Integer likeCount = 0;
    private Integer shareCount = 0;          // Koliko puta je deljen
    private Integer commentCount = 0;
    private Integer saveCount = 0;           // Koliko ljudi je sačuvalo video

    // Engagement analytics
    private Double watchCompletionRate = 0.0; // % koji pogledaju do kraja
    private Integer impressionCount = 0;      // Koliko puta je prikazan u feedu

    // Virality tracking
    private boolean isTrending = false;
    private Integer trendScore = 0;           // Algoritamski score za trending
    private LocalDateTime trendingAt;

    // Moderation
    private boolean approved = true;
    private boolean flagged = false;

    // Timestamps
    @CreationTimestamp
    private LocalDateTime createdAt;

    // Relationships
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "video", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<View> views = new ArrayList<>();

    @OneToMany(mappedBy = "video", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Like> likes = new ArrayList<>();

    @OneToMany(mappedBy = "video", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Share> shares = new ArrayList<>();
}