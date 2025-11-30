package com.worldFeedBackend.config;

import org.springframework.core.io.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.springframework.core.io.UrlResource;
import java.io.File;

@Service
@Slf4j
public class LocalStorageService {

    private final String uploadDir = "C:/Users/mesud/Desktop/World-feed-backend/worldFeedBackend/uploads/videos/";
    private final String baseUrl = "http://localhost:8080/files/";

    public String storeVideo(MultipartFile file) {
        try {
            // Kreiraj direktorijum ako ne postoji
            File directory = new File(uploadDir);
            if (!directory.exists()) {
                directory.mkdirs();
            }

            // Generiši jedinstveno ime fajla
            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            String filePath = uploadDir + fileName;

            // Sačuvaj fajl
            file.transferTo(new File(filePath));

            // Vrati URL za pristup
            return baseUrl + fileName;

        } catch (Exception e) {
            throw new RuntimeException("Failed to store video: " + e.getMessage());
        }
    }

    // Serviraj fajlove preko HTTP

    // ✅ ISPRAVNA IMPLEMENTACIJA
    @GetMapping("/files/{filename:.+}")
    public ResponseEntity<Resource> serveFile(@PathVariable String filename) {
        try {
            Path filePath = Paths.get(uploadDir).resolve(filename);
            Resource resource = new UrlResource(filePath.toUri()); // ✅ OVO JE U REDU!

            if (resource.exists() || resource.isReadable()) {
                return ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_TYPE, "video/mp4")
                        .body(resource); // ✅ resource je tipa Resource
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}