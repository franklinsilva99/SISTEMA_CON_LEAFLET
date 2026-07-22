package com.leaflet.application.dto;

/**
 * DTO de entrada/salida para el caso de uso.
 * Desacoplado de la entidad JPA y del modelo de dominio.
 */
public class AreaDto {

    private Long id;
    private String titulo;
    private String descripcion;
    private String geoJsonGeometry;

    public AreaDto() {
    }

    public AreaDto(Long id, String titulo, String descripcion, String geoJsonGeometry) {
        this.id = id;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.geoJsonGeometry = geoJsonGeometry;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getGeoJsonGeometry() { return geoJsonGeometry; }
    public void setGeoJsonGeometry(String geoJsonGeometry) { this.geoJsonGeometry = geoJsonGeometry; }
}