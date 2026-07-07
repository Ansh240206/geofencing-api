package com.example.geofencing.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GeofenceRequestDto {

    @NotBlank(message = "Geofence name is required")
    private String name;

    // For creating custom polygonal fences
    private List<CoordinateDto> coordinates;

    // For creating circular fences (center + radius)
    private Double centerLatitude;
    private Double centerLongitude;
    private Double radiusInMeters;
}
