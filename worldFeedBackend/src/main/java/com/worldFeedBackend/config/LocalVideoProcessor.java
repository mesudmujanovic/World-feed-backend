package com.worldFeedBackend.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.File;

@Service
@Slf4j
public class LocalVideoProcessor {

    private final String processingDir = "uploads/processed/";

    public String generateThumbnail(String videoUrl) {
        try {
            String inputPath = extractFilePath(videoUrl);
            String outputPath = processingDir + "thumb_" + System.currentTimeMillis() + ".jpg";

            // FFmpeg komanda za thumbnail
            ProcessBuilder pb = new ProcessBuilder(
                    "ffmpeg", "-i", inputPath, "-ss", "00:00:01", "-vframes", "1", outputPath
            );

            Process process = pb.start();
            process.waitFor();

            return "http://localhost:8080/files/" + new File(outputPath).getName();

        } catch (Exception e) {
            log.warn("Thumbnail generation failed, using default");
            return "http://localhost:8080/files/default-thumbnail.jpg";
        }
    }

    public String compressVideo(String videoUrl) {
        try {
            String inputPath = extractFilePath(videoUrl);
            String outputPath = processingDir + "compressed_" + System.currentTimeMillis() + ".mp4";

            // FFmpeg komanda za kompresiju
            ProcessBuilder pb = new ProcessBuilder(
                    "ffmpeg", "-i", inputPath, "-c:v", "libx264", "-crf", "23",
                    "-preset", "fast", "-c:a", "aac", outputPath
            );

            Process process = pb.start();
            process.waitFor();

            return "http://localhost:8080/files/" + new File(outputPath).getName();

        } catch (Exception e) {
            log.error("Compression failed, using original");
            return videoUrl;
        }
    }

    private String extractFilePath(String videoUrl) {
        // Konvertuj URL u file path
        return videoUrl.replace("http://localhost:8080/files/", "uploads/videos/");
    }
}