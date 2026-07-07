package com.example.geofencing.config;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import org.locationtech.jts.geom.Polygon;
import org.locationtech.jts.io.geojson.GeoJsonWriter;
import java.io.IOException;

public class PolygonSerializer extends JsonSerializer<Polygon> {
    private final GeoJsonWriter writer = new GeoJsonWriter();

    @Override
    public void serialize(Polygon value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        System.out.println("--- Custom PolygonSerializer called ---");
        if (value == null) {
            gen.writeNull();
            return;
        }
        gen.writeRawValue(writer.write(value));
    }
}
