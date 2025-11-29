package com.worldFeedBackend.model;

import lombok.Getter;
import lombok.Setter;

@Getter
public enum ProcessingStatus {
    UPLOADED,      // Video je uploadovan
    PROCESSING,    // U obradi
    READY,         // Spreman za prikaz
    FAILED         // Greška u obradi
}