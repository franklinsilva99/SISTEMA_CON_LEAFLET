package com.leaflet.infrastructure.rest;

import com.leaflet.application.dto.AreaDto;
import com.leaflet.application.usecase.GestionarAreaUseCase;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

/**
 * Controlador REST para /api/areas.
 * Usa el caso de uso de la capa de Aplicación (no toca repositorios ni JPA).
 */
@RestController
@RequestMapping("/api/areas")
public class AreaController {

    private static final Logger log = LoggerFactory.getLogger(AreaController.class);

    private final GestionarAreaUseCase useCase;

    public AreaController(GestionarAreaUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping
    public ResponseEntity<List<AreaDto>> listar() {
        log.debug("GET /api/areas");
        return ResponseEntity.ok(useCase.listarParaPoblacion());
    }

    @PostMapping
    public ResponseEntity<AreaDto> guardar(@Valid @RequestBody AreaDto dto) {
        log.info("POST /api/areas titulo={}", dto.getTitulo());
        AreaDto guardada = useCase.publicarArea(dto);
        return ResponseEntity
                .created(URI.create("/api/areas/" + guardada.getId()))
                .body(guardada);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        log.info("DELETE /api/areas/{}", id);
        useCase.darDeBajaArea(id);
        return ResponseEntity.noContent().build();
    }
}