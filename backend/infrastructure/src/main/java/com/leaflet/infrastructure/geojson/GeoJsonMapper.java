package com.leaflet.infrastructure.geojson;

import com.leaflet.domain.exception.ReglasNegocioException;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.Polygon;
import org.locationtech.jts.io.ParseException;
import org.locationtech.jts.io.geojson.GeoJsonReader;
import org.locationtech.jts.io.geojson.GeoJsonWriter;
import org.springframework.stereotype.Component;

/**
 * Traduce entre el String GeoJSON (Wire format) y el objeto Polygon de JTS
 * usado por Hibernate Spatial.
 */
@Component
public class GeoJsonMapper {

    private final GeoJsonReader reader = new GeoJsonReader();
    private final GeoJsonWriter writer = new GeoJsonWriter();

    /** Lee un String GeoJSON y devuelve un Polygon (lanza si no es Polygon). */
    public Polygon toPolygon(String geoJson) {
        if (geoJson == null || geoJson.isBlank()) {
            throw new ReglasNegocioException("La geometría GeoJSON es obligatoria");
        }
        try {
            Geometry geom = reader.read(geoJson);
            geom.setSRID(4326);
            if (!(geom instanceof Polygon poly)) {
                throw new ReglasNegocioException("Solo se admiten geometrías tipo Polygon");
            }
            return poly;
        } catch (ParseException e) {
            throw new ReglasNegocioException("GeoJSON inválido: " + e.getMessage(), e);
        }
    }

    /** Convierte un Polygon JTS a String GeoJSON. */
    public String toJson(Polygon polygon) {
        if (polygon == null) return null;
        return writer.write(polygon);
    }
}