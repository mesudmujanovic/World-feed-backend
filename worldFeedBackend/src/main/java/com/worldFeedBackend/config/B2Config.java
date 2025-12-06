package com.worldFeedBackend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

import java.net.URI;

@Configuration
public class B2Config {

//    @Bean
//    public S3Client b2client() {
//        return S3Client.builder()
//                .credentialsProvider(
//                        StaticCredentialsProvider.create(
//                                AwsBasicCredentials.create(
//                                        System.getenv("B2_KEY_ID"),
//                                        System.getenv("B2_APP_KEY")
//                                )
//                        )
//                )
//                .endpointOverride(URI.create("https://s3.eu-central-003.backblazeb2.com"))
//                .region(Region.of("eu-central-003"))
//                .build();
//    }
}
