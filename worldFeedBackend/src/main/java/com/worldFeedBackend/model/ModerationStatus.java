package com.worldFeedBackend.model;

import lombok.Getter;

@Getter
public enum ModerationStatus {
    PENDING,       // Čeka moderaciju
    PROCESSING,    // U toku obrade (Kafka)
    APPROVED,      // Odobreno
    REJECTED,      // Odbijeno
    FLAGGED        // Označeno za review
}