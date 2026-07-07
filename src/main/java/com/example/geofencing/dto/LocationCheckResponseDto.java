package com.example.geofencing.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LocationCheckResponseDto {
    private boolean insideAnyGeofence;
    private List<String> enteredGeofences;
}
