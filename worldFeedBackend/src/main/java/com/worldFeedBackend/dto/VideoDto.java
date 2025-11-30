package com.worldFeedBackend.dto;
import com.worldFeedBackend.model.ModerationStatus;
import com.worldFeedBackend.model.Video;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class VideoDto {
    private Long id;
    private String videoUrl;
    private String thumbnailUrl;
    private Double duration;
    private String caption;
    private String city;
    private String country;
    private Double latitude;
    private Double longitude;
    private Long userId;
    private ModerationStatus moderationStatus;
    private LocalDateTime createdAt;

    public static VideoDto fromEntity(Video video) {
        return VideoDto.builder()
                .id(video.getId())
                .videoUrl(video.getVideoUrl())
                .thumbnailUrl(video.getThumbnailUrl())
                .duration(video.getDuration())
                .caption(video.getCaption())
                .city(video.getCity())
                .country(video.getCountry())
                .latitude(video.getLatitude())
                .longitude(video.getLongitude())
                .userId(video.getUser() != null ? video.getUser().getId() : null)
                .moderationStatus(video.getModerationStatus())
                .createdAt(video.getCreatedAt())
                .build();
    }
}
