package com.worldFeedBackend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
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


@Entity
@Table(name = "videos")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Video {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String videoUrl;
    private String thumbnailUrl;

    @Column(nullable = false)
    private Double duration;

    @Column(columnDefinition = "GEOMETRY(Point, 4326)", nullable = false)
    private Point location;
    private String address;
    private String city;
    private String country;

    private String caption;
    private Double latitude;
    private Double longitude;
    private Integer viewCount = 0;
    private Integer likeCount = 0;
    private Integer shareCount = 0;
    private Integer commentCount = 0;
    private Integer saveCount = 0;

    private Double watchCompletionRate = 0.0;
    private Integer impressionCount = 0;

    private boolean isTrending = false;
    private Integer trendScore = 0;
    private LocalDateTime trendingAt;


    @CreationTimestamp
    private LocalDateTime createdAt;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = true)
    private User user;

    @JsonIgnore
    @OneToMany(mappedBy = "video", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<View> views = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "video", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Like> likes = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "video", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Share> shares = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    private ModerationStatus moderationStatus = ModerationStatus.PENDING;

    private String rejectionReason;
    private LocalDateTime moderatedAt;

    private String geographicRegion;

    @OneToMany(mappedBy = "video", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Comment> comments = new ArrayList<>();
}