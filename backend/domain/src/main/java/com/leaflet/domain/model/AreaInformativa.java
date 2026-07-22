package com.leaflet.domain.model;

import java.util.Objects;

/**
 * Entidad pura de dominio. No conoce JPA, ni GeoJSON parsers, ni Spring.
 */
public class AreaInformativa {

    private Long id;
    private String titulo;
    private String descripcion;
    private String geoJsonGeometry;

    public AreaInformativa() {
    }

    public AreaInformativa(Long id, String titulo, String descripcion, String geoJsonGeometry) {
        this.id = id;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.geoJsonGeometry = geoJsonGeometry;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getGeoJsonGeometry() {
        return geoJsonGeometry;
    }

    public void setGeoJsonGeometry(String geoJsonGeometry) {
        this.geoJsonGeometry = geoJsonGeometry;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AreaInformativa that)) return false;
        return Objects.equals(id, that.id)
                && Objects.equals(titulo, that.titulo)
                && Objects.equals(descripcion, that.descripcion)
                && Objects.equals(geoJsonGeometry, that.geoJsonGeometry);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, titulo, descripcion, geoJsonGeometry);
    }
}