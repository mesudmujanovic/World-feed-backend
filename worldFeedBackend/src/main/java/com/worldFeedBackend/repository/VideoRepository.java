package com.worldFeedBackend.repository;
import com.worldFeedBackend.model.ModerationStatus;
import com.worldFeedBackend.model.Video;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface VideoRepository extends JpaRepository<Video, Long> {
    // OVA METODA: Spring Data JPA automatski generiše upit:
    // "SELECT v.likeCount FROM Video v WHERE v.id = ?1"
    // MORAŠ DA IMAŠ polje 'likeCount' u Video entitetu!
    Integer findLikeCountById(Long videoId);

    // OVA METODA: Ažurira broj lajkova direktno u bazi
    // @Modifying znači da menja podatke (nije SELECT)
    // :delta može biti 1 (like) ili -1 (unlike)
    @Modifying
    @Query("UPDATE Video v SET v.likeCount = v.likeCount + :delta WHERE v.id = :videoId")
    void updateLikeCount(@Param("videoId") Long videoId, @Param("delta") Integer delta);

    // OVA METODA: Vraća listu svih video ID-jeva i njihovih likeCount
    // Koristi se za sinhronizaciju Redis ↔ PostgreSQL
    @Query("SELECT v.id, v.likeCount FROM Video v")
    List<Object[]> findAllVideoLikeCounts();
}