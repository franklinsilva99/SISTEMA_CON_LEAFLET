package com.leaflet.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.Polygon;

/**
 * Entidad JPA de la tabla areas_informativas.
 * Solo polylinegono (Polygon), SRID 4326.
 */
@Entity
@Table(name = "areas_informativas")
public class AreaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String titulo;

    private String descripcion;

    @Column(columnDefinition = "geometry(Polygon, 4326)", nullable = false)
    private Polygon geom;

    @Column(name = "creado_en", insertable = false, updatable = false)
    private java.time.Instant creadoEn;

    public AreaEntity() {
    }

    public AreaEntity(Long id, String titulo, String descripcion, Polygon geom) {
        this.id = id;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.geom = geom;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Polygon getGeom() { return geom; }
    public void setGeom(Polygon geom) { this.geom = geom; }

    public Geometry getGeometry() { return geom; }

    public java.time.Instant getCreadoEn() { return creadoEn; }
    public void setCreadoEn(java.time.Instant creadoEn) { this.creadoEn = creadoEn; }
}