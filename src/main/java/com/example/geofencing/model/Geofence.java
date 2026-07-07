package com.example.geofencing.model;

import jakarta.persistence.*;
import lombok.*;
import org.locationtech.jts.geom.Polygon;
import java.time.LocalDateTime;

@Entity
@Table(name = "geofences")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Geofence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    // Specifies column type geometry(Polygon, 4326) where 4326 represents GPS coordinate system WGS 84
    @Column(columnDefinition = "geometry(Polygon,4326)", nullable = false)
    private Polygon boundary;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    @com.fasterxml.jackson.databind.annotation.JsonSerialize(using = com.example.geofencing.config.PolygonSerializer.class)
    @com.fasterxml.jackson.databind.annotation.JsonDeserialize(using = com.example.geofencing.config.PolygonDeserializer.class)
    public Polygon getBoundary() {
        return this.boundary;
    }
}
