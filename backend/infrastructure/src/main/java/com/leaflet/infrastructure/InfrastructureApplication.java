package com.leaflet.infrastructure;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de arranque de Spring Boot. Escanea solo el paquete de infraestructura,
 * mantiene domain/application aislados (no son @Component/@Service).
 */
@SpringBootApplication(scanBasePackages = "com.leaflet.infrastructure")
public class InfrastructureApplication {

    public static void main(String[] args) {
        SpringApplication.run(InfrastructureApplication.class, args);
    }
}