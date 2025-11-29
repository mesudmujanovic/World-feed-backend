package com.worldFeedBackend.repository;

import com.worldFeedBackend.model.Like;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LikeRepository extends JpaRepository<Like, Long> {

    Optional<Like> findByUserIdAndVideoId(Long userId, Long videoId);
    boolean existsByUserIdAndVideoId(Long userId, Long videoId);

    List<Like> findByUserId(Long userId);
    List<Like> findByVideoId(Long videoId);

    long countByVideoId(Long videoId);
    long countByUserId(Long userId);

    void deleteByUserIdAndVideoId(Long userId, Long videoId);
}
