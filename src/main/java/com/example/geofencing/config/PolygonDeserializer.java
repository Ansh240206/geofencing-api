package com.example.geofencing.config;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import org.locationtech.jts.geom.Polygon;
import org.locationtech.jts.io.geojson.GeoJsonReader;
import java.io.IOException;

public class PolygonDeserializer extends JsonDeserializer<Polygon> {
    private final GeoJsonReader reader = new GeoJsonReader();

    @Override
    public Polygon deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        String json = p.readValueAsTree().toString();
        try {
            return (Polygon) reader.read(json);
        } catch (Exception e) {
            throw new IOException("Failed to parse Polygon GeoJSON: " + e.getMessage(), e);
        }
    }
}
