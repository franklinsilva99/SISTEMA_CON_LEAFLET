package com.leaflet.application.usecase;

import com.leaflet.application.dto.AreaDto;
import com.leaflet.domain.exception.ReglasNegocioException;
import com.leaflet.domain.model.AreaInformativa;
import com.leaflet.domain.port.AreaInformativaRepository;

import java.util.List;
import java.util.Objects;

/**
 * Caso de uso: gestión de áreas informativas.
 * Esta es la lógica de negocio pura; no conoce HTTP ni JPA.
 */
public class GestionarAreaUseCase {

    /** Área máxima permitida por polígono (km²). Sobreescribible desde config. */
    private final double areaMaxKm2;

    private final AreaInformativaRepository repository;

    public GestionarAreaUseCase(double areaMaxKm2, AreaInformativaRepository repository) {
        if (areaMaxKm2 <= 0) {
            throw new IllegalArgumentException("areaMaxKm2 debe ser positivo");
        }
        this.areaMaxKm2 = areaMaxKm2;
        this.repository = Objects.requireNonNull(repository, "repository");
    }

    public AreaDto publicarArea(AreaDto dto) {
        validar(dto);
        AreaInformativa area = toDomain(dto);
        AreaInformativa guardada = repository.guardar(area);
        return toDto(guardada);
    }

    public List<AreaDto> listarParaPoblacion() {
        return repository.obtenerTodas().stream()
                .map(this::toDto)
                .toList();
    }

    public void darDeBajaArea(Long id) {
        if (id == null || id <= 0) {
            throw new ReglasNegocioException("El id del área es inválido");
        }
        if (!repository.existePorId(id)) {
            throw new ReglasNegocioException("El área con id " + id + " no existe");
        }
        repository.eliminar(id);
    }

    private void validar(AreaDto dto) {
        if (dto == null) {
            throw new ReglasNegocioException("El cuerpo del área no puede ser nulo");
        }
        if (dto.getTitulo() == null || dto.getTitulo().isBlank()) {
            throw new ReglasNegocioException("El título es obligatorio");
        }
        if (dto.getTitulo().length() > 150) {
            throw new ReglasNegocioException("El título no puede superar los 150 caracteres");
        }
        if (dto.getGeoJsonGeometry() == null || dto.getGeoJsonGeometry().isBlank()) {
            throw new ReglasNegocioException("La geometría GeoJSON es obligatoria");
        }
        String geo = dto.getGeoJsonGeometry().toLowerCase();
        if (!geo.contains("\"type\"") || !geo.contains("\"polygon\"")) {
            throw new ReglasNegocioException("Solo se admiten geometrías tipo Polygon");
        }
        // Validación de área máxima delegada al adapter, que conoce la geometría.
    }

    private AreaInformativa toDomain(AreaDto dto) {
        return new AreaInformativa(dto.getId(), dto.getTitulo(), dto.getDescripcion(), dto.getGeoJsonGeometry());
    }

    private AreaDto toDto(AreaInformativa a) {
        return new AreaDto(a.getId(), a.getTitulo(), a.getDescripcion(), a.getGeoJsonGeometry());
    }

    public double getAreaMaxKm2() {
        return areaMaxKm2;
    }
}