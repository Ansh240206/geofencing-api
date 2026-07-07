package com.example.geofencing.service;

import com.example.geofencing.dto.*;
import com.example.geofencing.model.Geofence;
import com.example.geofencing.repository.GeofenceRepository;
import lombok.RequiredArgsConstructor;
import org.locationtech.jts.geom.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GeofenceService {

    private final GeofenceRepository geofenceRepository;
    private final GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);

    @Transactional
    public GeofenceResponseDto createGeofence(GeofenceRequestDto request) {
        Polygon boundary;

        if (request.getCoordinates() != null && !request.getCoordinates().isEmpty()) {
            // Build polygon from list of coordinates
            List<CoordinateDto> coordinates = request.getCoordinates();
            Coordinate[] jtsCoords = new Coordinate[coordinates.size() + 1];
            for (int i = 0; i < coordinates.size(); i++) {
                jtsCoords[i] = new Coordinate(coordinates.get(i).getLongitude(), coordinates.get(i).getLatitude());
            }
            // Close the polygon
            jtsCoords[coordinates.size()] = jtsCoords[0];
            boundary = geometryFactory.createPolygon(jtsCoords);
        } else if (request.getCenterLatitude() != null && request.getCenterLongitude() != null && request.getRadiusInMeters() != null) {
            // Generate circular polygon approximation
            boundary = createCirclePolygon(
                    request.getCenterLongitude(),
                    request.getCenterLatitude(),
                    request.getRadiusInMeters()
            );
        } else {
            throw new IllegalArgumentException("Either a list of coordinates or center + radius must be provided");
        }

        Geofence geofence = Geofence.builder()
                .name(request.getName())
                .boundary(boundary)
                .build();

        Geofence savedGeofence = geofenceRepository.save(geofence);
        return mapToResponseDto(savedGeofence);
    }

    public List<GeofenceResponseDto> getAllGeofences() {
        return geofenceRepository.findAll().stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    public LocationCheckResponseDto checkLocation(LocationCheckRequestDto request) {
        CoordinateDto userCoord = request.getLocation();
        Point point = geometryFactory.createPoint(new Coordinate(userCoord.getLongitude(), userCoord.getLatitude()));

        List<Geofence> matches = geofenceRepository.findContainingGeofences(point);

        List<String> enteredFences = matches.stream()
                .map(Geofence::getName)
                .collect(Collectors.toList());

        return LocationCheckResponseDto.builder()
                .insideAnyGeofence(!enteredFences.isEmpty())
                .enteredGeofences(enteredFences)
                .build();
    }

    public List<GeofenceResponseDto> getNearbyGeofences(double latitude, double longitude, double radiusInMeters) {
        Point point = geometryFactory.createPoint(new Coordinate(longitude, latitude));
        return geofenceRepository.findGeofencesWithinDistance(point, radiusInMeters).stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    private GeofenceResponseDto mapToResponseDto(Geofence geofence) {
        Polygon boundary = geofence.getBoundary();
        List<CoordinateDto> coordinates = Arrays.stream(boundary.getExteriorRing().getCoordinates())
                .map(c -> new CoordinateDto(c.y, c.x)) // y is latitude, x is longitude
                .collect(Collectors.toList());

        return GeofenceResponseDto.builder()
                .id(geofence.getId())
                .name(geofence.getName())
                .coordinates(coordinates)
                .createdAt(geofence.getCreatedAt())
                .build();
    }

    private Polygon createCirclePolygon(double centerLon, double centerLat, double radiusInMeters) {
        double earthRadius = 6378137.0; // WGS84 major axis in meters
        int numPoints = 32;
        Coordinate[] coords = new Coordinate[numPoints + 1];

        for (int i = 0; i < numPoints; i++) {
            double angle = 2 * Math.PI * i / numPoints;
            double dx = radiusInMeters * Math.cos(angle);
            double dy = radiusInMeters * Math.sin(angle);

            double deltaLat = dy / earthRadius * (180.0 / Math.PI);
            double deltaLon = dx / (earthRadius * Math.cos(centerLat * Math.PI / 180.0)) * (180.0 / Math.PI);

            coords[i] = new Coordinate(centerLon + deltaLon, centerLat + deltaLat);
        }
        coords[numPoints] = coords[0];

        return geometryFactory.createPolygon(coords);
    }
}
