package com.worldFeedBackend.dto.like;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LikeEvent {
    private Long userId;      // Ko je lajkovao
    private Long videoId;     // Šta je lajkovano
    private boolean liked;    // true = like, false = unlike
    private Long timestamp;   // Kada se desilo (ms od epoch)

    // SERIALIZACIJA: Java objekat → JSON → Kafka message
    // DESERIALIZACIJA: Kafka message → JSON → Java objekat
    // BEZ OVOGA? Ne bi mogli da pratimo like-ove kasnije.
}