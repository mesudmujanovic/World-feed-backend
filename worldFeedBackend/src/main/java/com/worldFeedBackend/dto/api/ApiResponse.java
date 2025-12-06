package com.worldFeedBackend.dto.api;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL) // Ne prikazuj null polja u JSON-u
public class ApiResponse<T> {
    public boolean success;    // da li je operacija uspela
    private String message;     // poruka za korisnika
    private T data;             // stvarni podaci (LikeResponse, Video itd)
    private LocalDateTime timestamp; // kada je odgovor kreiran

    public static <T> ApiResponse<T> success(T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .data(data)
                .timestamp(LocalDateTime.now())
                .build();
    }

    // A ako hoćeš i sa podacima (za error response):
    public static <T> ApiResponse<T> error(String message) {
        return ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();
    }
}