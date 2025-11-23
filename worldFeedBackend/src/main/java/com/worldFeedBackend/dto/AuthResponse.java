package com.worldFeedBackend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
public class AuthResponse {
    private String username;
    private Long id;
    private Integer totalCoins;
}
