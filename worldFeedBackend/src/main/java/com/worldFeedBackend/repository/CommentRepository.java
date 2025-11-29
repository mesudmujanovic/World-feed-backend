package com.worldFeedBackend.repository;

import com.worldFeedBackend.model.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByVideoIdOrderByCreatedAtDesc(Long videoId);
    Page<Comment> findByVideoIdOrderByCreatedAtDesc(Long videoId, Pageable pageable);

    List<Comment> findByUserIdOrderByCreatedAtDesc(Long userId);

    long countByVideoId(Long videoId);
    long countByUserId(Long userId);
}
