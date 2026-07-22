package com.leaflet.infrastructure.geojson;

import com.leaflet.domain.exception.ReglasNegocioException;
import org.junit.jupiter.api.Test;
import org.locationtech.jts.geom.Polygon;

import static org.junit.jupiter.api.Assertions.*;

class GeoJsonMapperTest {

    private final GeoJsonMapper mapper = new GeoJsonMapper();

    @Test
    void toPolygon_valido() {
        String geo = "{\"type\":\"Polygon\",\"coordinates\":[" +
                "[[0,0],[1,0],[1,1],[0,1],[0,0]]]}";
        Polygon poly = mapper.toPolygon(geo);
        assertNotNull(poly);
        assertEquals(4326, poly.getSRID());
        assertEquals(5, poly.getNumPoints());
    }

    @Test
    void toPolygon_noEsPolygon_lanza() {
        String geo = "{\"type\":\"Point\",\"coordinates\":[1,1]}";
        ReglasNegocioException ex = assertThrows(ReglasNegocioException.class, () -> mapper.toPolygon(geo));
        assertTrue(ex.getMessage().toLowerCase().contains("polygon"));
    }

    @Test
    void toPolygon_geoJsonInvalido_lanza() {
        assertThrows(ReglasNegocioException.class, () -> mapper.toPolygon("no es geojson"));
    }

    @Test
    void toPolygon_vacio_lanza() {
        assertThrows(ReglasNegocioException.class, () -> mapper.toPolygon(""));
        assertThrows(ReglasNegocioException.class, () -> mapper.toPolygon(null));
    }

    @Test
    void toJson_roundtrip() {
        String geo = "{\"type\":\"Polygon\",\"coordinates\":[" +
                "[[0,0],[1,0],[1,1],[0,1],[0,0]]]}";
        Polygon poly = mapper.toPolygon(geo);
        String json = mapper.toJson(poly);
        assertNotNull(json);
        assertTrue(json.contains("\"Polygon\""));
    }

    @Test
    void toJson_null_retornaNull() {
        assertNull(mapper.toJson(null));
    }
}