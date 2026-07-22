package com.leaflet.domain.port;

import com.leaflet.domain.model.AreaInformativa;

import java.util.List;

/**
 * Puerto de salida (output port). La implementación concreta vive en la capa
 * de infraestructura, el dominio solo declara qué necesita.
 */
public interface AreaInformativaRepository {

    AreaInformativa guardar(AreaInformativa area);

    List<AreaInformativa> obtenerTodas();

    boolean existePorId(Long id);

    void eliminar(Long id);
}