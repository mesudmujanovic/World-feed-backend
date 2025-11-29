package com.worldFeedBackend.repository;

import com.worldFeedBackend.model.Share;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShareRepository extends JpaRepository<Share, Long> {

    List<Share> findByUserId(Long userId);
    List<Share> findByVideoId(Long videoId);

    long countByVideoId(Long videoId);
    long countByUserId(Long userId);

    // Platform-specific sharing
    long countByVideoIdAndPlatform(Long videoId, String platform);
    List<Share> findByPlatform(String platform);
}
