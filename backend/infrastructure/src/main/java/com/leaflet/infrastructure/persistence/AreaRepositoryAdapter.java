package com.leaflet.infrastructure.persistence;

import com.leaflet.domain.exception.ReglasNegocioException;
import com.leaflet.domain.model.AreaInformativa;
import com.leaflet.domain.port.AreaInformativaRepository;
import com.leaflet.infrastructure.geojson.GeoJsonMapper;
import org.locationtech.jts.geom.Polygon;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Adaptador de salida: implementa AreaInformativaRepository (del dominio)
 * usando Spring Data JPA y el GeoJsonMapper.
 */
@Repository
@Transactional
public class AreaRepositoryAdapter implements AreaInformativaRepository {

    private final AreaJpaRepository jpaRepository;
    private final GeoJsonMapper geoJsonMapper;

    public AreaRepositoryAdapter(AreaJpaRepository jpaRepository, GeoJsonMapper geoJsonMapper) {
        this.jpaRepository = jpaRepository;
        this.geoJsonMapper = geoJsonMapper;
    }

    @Override
    public AreaInformativa guardar(AreaInformativa area) {
        Polygon polygon = geoJsonMapper.toPolygon(area.getGeoJsonGeometry());
        AreaEntity entity = new AreaEntity(area.getId(), area.getTitulo(), area.getDescripcion(), polygon);
        AreaEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AreaInformativa> obtenerTodas() {
        return jpaRepository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existePorId(Long id) {
        return jpaRepository.existsById(id);
    }

    @Override
    public void eliminar(Long id) {
        if (!jpaRepository.existsById(id)) {
            throw new ReglasNegocioException("El área con id " + id + " no existe");
        }
        jpaRepository.deleteById(id);
    }

    private AreaInformativa toDomain(AreaEntity e) {
        return new AreaInformativa(
                e.getId(),
                e.getTitulo(),
                e.getDescripcion(),
                geoJsonMapper.toJson(e.getGeom())
        );
    }
}