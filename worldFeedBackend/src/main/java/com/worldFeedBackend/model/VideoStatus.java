package com.worldFeedBackend.model;

import lombok.Getter;

@Getter
public enum VideoStatus {
    UPLOADING,      // Početak uploada
    PROCESSING,     // Kompresija, thumbnail, AI mod
    READY,          // Spreman za streaming
    FAILED,         // Nešto nije uspelo
    ARCHIVED        // Premesten u cold storage
}