package com.worldFeedBackend.repository;

import com.worldFeedBackend.model.Like;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LikeRepository extends JpaRepository<Like, Long> {

    // Proverava da li user već lajkovao video
    // Spring generiše: SELECT COUNT(*) > 0 FROM likes WHERE user_id = ? AND video_id = ?
    boolean existsByUserIdAndVideoId(Long userId, Long videoId);

    // Briše like određenog usera za određeni video
    @Modifying
    @Query("DELETE FROM Like l WHERE l.user.id = :userId AND l.video.id = :videoId")
    void deleteByUserIdAndVideoId(@Param("userId") Long userId,
                                  @Param("videoId") Long videoId);

    // Pronalazi konkretan Like entitet (ako postoji)
    Optional<Like> findByUserIdAndVideoId(Long userId, Long videoId);

    // Vraća listu ID-jeva svih usera koji su lajkovali dati video
    // Koristi se za oporavak Redis-a nakon pada
    @Query("SELECT l.user.id FROM Like l WHERE l.video.id = :videoId")
    List<Long> findUserIdsByVideoId(@Param("videoId") Long videoId);

    @Query("SELECT COUNT(l) FROM Like l WHERE l.video.id = :videoId")
    Long countByVideoId(@Param("videoId") Long videoId);
}
