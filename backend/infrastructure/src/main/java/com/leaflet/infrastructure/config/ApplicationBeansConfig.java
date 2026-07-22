package com.leaflet.infrastructure.config;

import com.leaflet.application.usecase.GestionarAreaUseCase;
import com.leaflet.domain.port.AreaInformativaRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de beans de la capa de Aplicación (no Component-scan); así
 * Infrastructure reconoce a Application sin que esta dependa de Spring.
 */
@Configuration
public class ApplicationBeansConfig {

    @Bean
    public GestionarAreaUseCase gestionarAreaUseCase(
            @Value("${app.areas.area-max-km2:500}") double areaMaxKm2,
            AreaInformativaRepository repository) {
        return new GestionarAreaUseCase(areaMaxKm2, repository);
    }
}