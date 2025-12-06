package com.worldFeedBackend.service.redis;

import com.worldFeedBackend.repository.LikeRepository;
import com.worldFeedBackend.repository.VideoRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.Set;

import static com.worldFeedBackend.service.LikeService.USER_LIKES_KEY_PREFIX;
import static com.worldFeedBackend.service.LikeService.VIDEO_LIKES_COUNT_KEY_PREFIX;

@Component
@Slf4j
@RequiredArgsConstructor
public class LikeCountSyncService {

    private final StringRedisTemplate redisTemplate;
    private final VideoRepository videoRepository;
    private final LikeRepository likeRepository;

    // SINHRONIZACIJA SVAKIH SAT VRREMENA
    @Scheduled(cron = "0 0 * * * *") // svakog sata u 0 minuta
    @Transactional
    public void syncLikeCounts() {
        log.info("Starting Redis ↔ PostgreSQL like count sync");

        // KORAK 1: UZMI SVE VIDEO ID-JEVE IZ REDIS-A
        Set<String> redisKeys = redisTemplate.keys(VIDEO_LIKES_COUNT_KEY_PREFIX + "*");

        int updated = 0;
        int errors = 0;

        for (String redisKey : redisKeys) {
            try {
                // Izdvoji videoId iz ključa: "likes:video:count:123" → "123"
                String videoIdStr = redisKey.substring(VIDEO_LIKES_COUNT_KEY_PREFIX.length());
                Long videoId = Long.parseLong(videoIdStr);

                // Uzmi count iz Redis-a
                String countStr = redisTemplate.opsForValue().get(redisKey);
                if (countStr == null) continue;

                Integer redisCount = Integer.parseInt(countStr);

                // Uzmi count iz baze
                Integer dbCount = videoRepository.findLikeCountById(videoId);

                // PROVERI DRIFT (odstupanje)
                if (dbCount == null || Math.abs(redisCount - dbCount) > 0) {
                    // ACOUNTIRAJ: Redis je source of truth
                    videoRepository.updateLikeCount(videoId, redisCount);
                    updated++;
                    log.debug("Synced video {}: Redis={}, DB={}",
                            videoId, redisCount, dbCount);
                }

            } catch (Exception e) {
                log.error("Failed to sync key: {}", redisKey, e);
                errors++;
            }
        }

        log.info("Sync completed: {} updated, {} errors", updated, errors);
    }

    // RECOVERY: AKO REDIS PADNE, RECONSTRUCT IZ BAZE
    public void recoverFromDatabase() {
        log.warn("Redis recovery started from database");

        // Uzmi sve videoe sa like-ovima
        List<Object[]> videoCounts = videoRepository.findAllVideoLikeCounts();

        for (Object[] row : videoCounts) {
            Long videoId = (Long) row[0];
            Long count = (Long) row[1];

            // Popuni Redis
            redisTemplate.opsForValue().set(
                    VIDEO_LIKES_COUNT_KEY_PREFIX + videoId,
                    count.toString(),
                    Duration.ofDays(1)
            );

            // Za svaki video, popuni i user like set-ove
            List<Long> userIds = likeRepository.findUserIdsByVideoId(videoId);
            for (Long userId : userIds) {
                redisTemplate.opsForSet().add(
                        USER_LIKES_KEY_PREFIX + userId,
                        videoId.toString()
                );
            }
        }

        log.info("Redis recovery completed: {} videos restored", videoCounts.size());
    }
}