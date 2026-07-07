package com.example.geofencing.repository;

import com.example.geofencing.model.Geofence;
import org.locationtech.jts.geom.Point;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface GeofenceRepository extends JpaRepository<Geofence, Long> {

    // Native query to check which geofences contain the given point coordinate.
    // Uses ST_Contains(boundary, :point) which returns true if the point falls inside the polygon boundary.
    @Query(value = "SELECT * FROM geofences g WHERE ST_Contains(g.boundary, :point) = true", nativeQuery = true)
    List<Geofence> findContainingGeofences(@Param("point") Point point);

    // Native query to check for geofences that are within a specific distance (in meters) from a point.
    // We cast boundary and point to geography to calculate real-world distance in meters instead of degrees.
    @Query(value = "SELECT * FROM geofences g WHERE ST_DWithin(CAST(g.boundary AS geography), CAST(:point AS geography), :distanceInMeters) = true", nativeQuery = true)
    List<Geofence> findGeofencesWithinDistance(@Param("point") Point point, @Param("distanceInMeters") double distanceInMeters);
}
