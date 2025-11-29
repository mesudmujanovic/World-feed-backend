package com.worldFeedBackend.repository;


import com.worldFeedBackend.model.View;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ViewRepository extends JpaRepository<View, Long> {

    List<View> findByVideoId(Long videoId);
    List<View> findByUserId(Long userId);

    // Provera da li je korisnik već gledao video
    boolean existsByUserIdAndVideoId(Long userId, Long videoId);

    // Engagement metrike
    long countByVideoId(Long videoId);
    long countByVideoIdAndCompletedTrue(Long videoId);

    // Vremenske statistike
    @Query("SELECT COUNT(v) FROM View v WHERE v.video.id = :videoId AND v.viewedAt > :since")
    long countRecentViews(@Param("videoId") Long videoId, @Param("since") LocalDateTime since);

    // Prosjek watch duration po videu
    @Query("SELECT AVG(v.watchDuration) FROM View v WHERE v.video.id = :videoId")
    Double findAverageWatchDurationByVideoId(@Param("videoId") Long videoId);
}
