package com.worldFeedBackend.dto.video;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;


@Data
public class VideoUploadRequest {

    @NotNull(message = "Video file is required")
    private MultipartFile video;

    @NotNull(message = "Latitude is required")
    @Min(value = -90, message = "Latitude must be between -90 and 90")
    @Max(value = 90, message = "Latitude must be between -90 and 90")
    private Double latitude;

    @NotNull(message = "Longitude is required")
    @Min(value = -180, message = "Longitude must be between -180 and 180")
    @Max(value = 180, message = "Longitude must be between -180 and 180")
    private Double longitude;

    @Size(max = 2200, message = "Caption must be less than 2200 characters")
    private String caption;

    private String city;
    private String country;
    private String address;

    // Opciono: dužina videa (frontend može da pošalje)
    private Double duration;
}