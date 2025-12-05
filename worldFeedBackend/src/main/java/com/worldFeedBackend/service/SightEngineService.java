package com.worldFeedBackend.service;

import io.lettuce.core.dynamic.annotation.Value;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
@RequiredArgsConstructor
public class SightEngineService {

//    private final WebClient client = WebClient.create("https://api.sightengine.com/1.0");
//
//    @Value("${sightengine.api_user}")
//    private String apiUser;
//
//    @Value("${sightengine.api_secret}")
//    private String apiSecret;
//
//    public Mono<SightEngineResponse> moderateVideo(String videoUrl) {
//        return client.get()
//                .uri(uriBuilder -> uriBuilder
//                        .path("/video/check.json")
//                        .queryParam("models", "nudity,weapon,violence,alcohol")
//                        .queryParam("url", videoUrl)
//                        .queryParam("api_user", apiUser)
//                        .queryParam("api_secret", apiSecret)
//                        .build())
//                .retrieve()
//                .bodyToMono(SightEngineResponse.class);
//    }
}
