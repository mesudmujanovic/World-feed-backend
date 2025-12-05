package com.worldFeedBackend.dto.video;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LocationDTO {
    private Double latitude;
    private Double longitude;
    private String address;
    private String city;
    private String country;
    private String geographicRegion;
    private String formattedAddress;

    // Extra info za mapu
    private String timezone;
    private String countryCode;
    private String continent;
}
