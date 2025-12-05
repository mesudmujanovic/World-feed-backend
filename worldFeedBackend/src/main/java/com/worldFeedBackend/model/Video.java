package com.worldFeedBackend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.locationtech.jts.geom.Point;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "videos", indexes = {
        @Index(name = "idx_video_location", columnList = "location"),
        @Index(name = "idx_video_created", columnList = "createdAt DESC"),
        @Index(name = "idx_video_user", columnList = "user_id"),
        @Index(name = "idx_video_status", columnList = "status"),
        @Index(name = "idx_video_moderation", columnList = "moderationStatus"),
        @Index(name = "idx_video_trending", columnList = "trendScore DESC, createdAt DESC")
})
public class Video {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ===== STORAGE & FILES =====
    @Column(nullable = false)
    private String storageKey; // "videos/user_123/uuid.mp4" - OBAVEZNO

    private String thumbnailKey; // "thumbnails/user_123/uuid.jpg"
    private String cdnProvider = "backblaze"; // "backblaze", "digitalocean", "cloudflare"

    @Enumerated(EnumType.STRING)
    private VideoStatus status = VideoStatus.UPLOADING;

    // File metadata
    @Column(nullable = false)
    private Double duration; // u sekundama

    private Long fileSizeBytes;
    private String resolution; // "1920x1080"
    private String videoCodec = "h264";
    private String originalFilename;

    // Storage lifecycle
    private boolean archived = false;
    private LocalDateTime archivedAt;
    private String archiveStorageKey; // Ako premestiš na cold storage

    // ===== GEO LOCATION =====
    @Column(columnDefinition = "GEOMETRY(Point, 4326)", nullable = false)
    private Point location; // PostGIS point

    private String address;
    private String city;
    private String country;
    private String geographicRegion; // "balkan", "europe", etc.

    // ===== CONTENT & METADATA =====
    private String caption;

    // ===== ENGAGEMENT METRICS =====
    private Integer viewCount = 0;
    private Integer likeCount = 0;
    private Integer shareCount = 0;
    private Integer commentCount = 0;
    private Integer saveCount = 0;
    private Integer impressionCount = 0;

    private Double watchCompletionRate = 0.0;

    // Trending algorithm
    private boolean isTrending = false;
    private Integer trendScore = 0;
    private LocalDateTime trendingAt;

    // ===== MODERATION =====
    @Enumerated(EnumType.STRING)
    private ModerationStatus moderationStatus = ModerationStatus.PENDING;

    private String rejectionReason;
    private LocalDateTime moderatedAt;

    // ===== RELATIONS =====
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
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

    @OneToMany(mappedBy = "video", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Comment> comments = new ArrayList<>();

    // ===== TRANSIENT FIELDS (ne čuvaju se u bazi) =====
    @Transient
    private String playbackUrl; // Generiše se u servisu!

    @Transient
    private String thumbnailUrl; // Generiše se u servisu!

    @Transient
    private Double distanceFromViewer; // Za feed algoritam

    // ===== TIMESTAMPS =====
    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    // ===== POMOĆNE METODE =====
    public boolean isReadyForStreaming() {
        return status == VideoStatus.READY &&
                moderationStatus == ModerationStatus.APPROVED;
    }

    public boolean isPublic() {
        return isReadyForStreaming() && user != null && !user.isPrivate();
    }

    public String getFileExtension() {
        if (originalFilename == null) return "mp4";
        int dotIndex = originalFilename.lastIndexOf('.');
        return dotIndex > 0 ? originalFilename.substring(dotIndex + 1) : "mp4";
    }
}