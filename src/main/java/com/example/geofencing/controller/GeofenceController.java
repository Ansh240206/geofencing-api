package com.example.geofencing.controller;

import com.example.geofencing.dto.*;
import com.example.geofencing.service.GeofenceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/geofences")
@RequiredArgsConstructor
public class GeofenceController {

    private final GeofenceService geofenceService;

    @PostMapping
    public ResponseEntity<GeofenceResponseDto> createGeofence(@Valid @RequestBody GeofenceRequestDto request) {
        GeofenceResponseDto geofence = geofenceService.createGeofence(request);
        return new ResponseEntity<>(geofence, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<GeofenceResponseDto>> getAllGeofences() {
        List<GeofenceResponseDto> geofences = geofenceService.getAllGeofences();
        return ResponseEntity.ok(geofences);
    }

    @PostMapping("/check")
    public ResponseEntity<LocationCheckResponseDto> checkLocation(@Valid @RequestBody LocationCheckRequestDto request) {
        LocationCheckResponseDto response = geofenceService.checkLocation(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/nearby")
    public ResponseEntity<List<GeofenceResponseDto>> getNearbyGeofences(
            @RequestParam("latitude") double latitude,
            @RequestParam("longitude") double longitude,
            @RequestParam(value = "radiusInMeters", defaultValue = "5000") double radiusInMeters) {
        List<GeofenceResponseDto> geofences = geofenceService.getNearbyGeofences(latitude, longitude, radiusInMeters);
        return ResponseEntity.ok(geofences);
    }
}
