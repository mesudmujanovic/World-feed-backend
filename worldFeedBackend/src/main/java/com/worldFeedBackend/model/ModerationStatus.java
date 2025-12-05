package com.worldFeedBackend.model;

import lombok.Getter;

@Getter
public enum ModerationStatus {
    PENDING,        // Čeka moderaciju
    APPROVED,       // Odobreno
    REJECTED,       // Odbijeno
    MANUAL_REVIEW   // Treba ručna provera
}