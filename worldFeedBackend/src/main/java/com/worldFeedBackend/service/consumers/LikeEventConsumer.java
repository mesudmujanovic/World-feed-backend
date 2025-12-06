package com.worldFeedBackend.service.consumers;

import com.worldFeedBackend.dto.like.LikeEvent;
import com.worldFeedBackend.model.Like;
import com.worldFeedBackend.model.User;
import com.worldFeedBackend.model.Video;
import com.worldFeedBackend.repository.LikeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

@Component
@Slf4j
@RequiredArgsConstructor
public class LikeEventConsumer {

    private final LikeRepository likeRepository;

    // BATCH PROCESSING: umesto 1-by-1, grupisanje
    private final BlockingQueue<LikeEvent> eventQueue = new LinkedBlockingQueue<>(10000);

    @KafkaListener(topics = "like-events", groupId = "like-persistence-group")
    public void consume(LikeEvent event) {
        // Ovo se poziva za SVÄKI Kafka message
        // Umesto da odmah snimimo u bazu, stavimo u queue
        eventQueue.offer(event); // Non-blocking add

        // Ako je queue skoro pun, pokreni batch processing
        if (eventQueue.size() >= 1000) {
            processBatch();
        }
    }

    // SCHEDULED BATCH PROCESSING - svakih 5 sekundi
    @Scheduled(fixedDelay = 5000)
    public void scheduledBatchProcess() {
        if (!eventQueue.isEmpty()) {
            processBatch();
        }
    }

    @Transactional
    public void processBatch() {
        List<LikeEvent> batch = new ArrayList<>();
        eventQueue.drainTo(batch, 1000); // Uzmi do 1000 event-ova

        if (batch.isEmpty()) return;

        List<Like> likesToSave = new ArrayList<>();
        List<Like> likesToDelete = new ArrayList<>();

        for (LikeEvent event : batch) {
            if (event.isLiked()) {
                // KREIRAJ LIKE
                Like like = Like.builder()
                        .user(User.builder().id(event.getUserId()).build())
                        .video(Video.builder().id(event.getVideoId()).build())
                        .build();
                likesToSave.add(like);
            } else {
                // OBRISI LIKE
                likesToDelete.add(Like.builder()
                        .user(User.builder().id(event.getUserId()).build())
                        .video(Video.builder().id(event.getVideoId()).build())
                        .build());
            }
        }

        // BATCH SAVE - 1000 inserta u JEDNOM SQL upitu
        if (!likesToSave.isEmpty()) {
            likeRepository.saveAll(likesToSave);
        }

        // BATCH DELETE
        if (!likesToDelete.isEmpty()) {
            likeRepository.deleteAllInBatch(likesToDelete);
        }

        log.info("Processed batch of {} like events", batch.size());
    }
}