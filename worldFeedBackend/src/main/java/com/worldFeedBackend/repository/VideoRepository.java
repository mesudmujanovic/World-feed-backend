package com.worldFeedBackend.repository;
import com.worldFeedBackend.model.ModerationStatus;
import com.worldFeedBackend.model.Video;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface VideoRepository extends JpaRepository<Video, Long> {

    // Osnovni upiti
    List<Video> findByUserId(Long userId);
    Page<Video> findByUserId(Long userId, Pageable pageable);

    // Geospatial upiti - SRŽ WORLD FEED!
//    @Query(value = "SELECT v FROM Video v WHERE ST_DWithin(v.location, ST_SetSRID(ST_MakePoint(:lng, :lat), 4326), :radius) = true")
//    Page<Video> findVideosNearLocation(@Param("lat") double latitude,
//                                       @Param("lng") double longitude,
//                                       @Param("radius") double radiusInMeters,
//                                       Pageable pageable);

    // Po gradu/državi
    Page<Video> findByCity(String city, Pageable pageable);
    Page<Video> findByCountry(String country, Pageable pageable);

    // Trending upiti
    List<Video> findByIsTrendingTrueOrderByTrendScoreDesc();
    List<Video> findTop20ByOrderByTrendScoreDesc();
    List<Video> findTop20ByOrderByViewCountDesc();
    List<Video> findTop20ByOrderByShareCountDesc();

    // Moderacija
    Page<Video> findByModerationStatus(ModerationStatus status, Pageable pageable);
    List<Video> findByModerationStatusAndCreatedAtBefore(ModerationStatus status, LocalDateTime date);

    // Engagement analytics
    @Query("SELECT v FROM Video v WHERE v.watchCompletionRate > :minRate ORDER BY v.viewCount DESC")
    List<Video> findHighEngagementVideos(@Param("minRate") double minCompletionRate);

    // Vremenski filteri
    List<Video> findByCreatedAtAfter(LocalDateTime date);
    Page<Video> findByCreatedAtAfter(LocalDateTime date, Pageable pageable);

    // Brojanje za statistike
    long countByUserId(Long userId);
    long countByCity(String city);
    long countByCountry(String country);
}