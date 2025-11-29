package com.worldFeedBackend.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "shares")
@Data
public class Share {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "video_id", nullable = false) // ✅ DODAJ OVO!
    private Video video;

    private String platform; // "instagram", "tiktok", "twitter", "whatsapp"
    private Integer sharesCount = 1; // Može deliti više puta

    @CreationTimestamp
    private LocalDateTime sharedAt;
}