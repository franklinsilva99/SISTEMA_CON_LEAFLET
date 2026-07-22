package com.leaflet.application.usecase;

import com.leaflet.application.dto.AreaDto;
import com.leaflet.domain.exception.ReglasNegocioException;
import com.leaflet.domain.model.AreaInformativa;
import com.leaflet.domain.port.AreaInformativaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GestionarAreaUseCaseTest {

    private AreaInformativaRepository repository;
    private GestionarAreaUseCase useCase;

    @BeforeEach
    void setUp() {
        repository = mock(AreaInformativaRepository.class);
        useCase = new GestionarAreaUseCase(500.0, repository);
    }

    @Test
    void publicarArea_delegaEnRepositorio() {
        AreaDto dto = new AreaDto(null, "Alerta", "Detalle",
                "{\"type\":\"Polygon\",\"coordinates\":[]}");
        when(repository.guardar(any())).thenReturn(new AreaInformativa(7L, "Alerta", "Detalle", "{}"));

        AreaDto result = useCase.publicarArea(dto);

        assertEquals(7L, result.getId());
        ArgumentCaptor<AreaInformativa> captor = ArgumentCaptor.forClass(AreaInformativa.class);
        verify(repository).guardar(captor.capture());
        assertEquals("Alerta", captor.getValue().getTitulo());
    }

    @Test
    void publicarArea_tituloVacio_lanza() {
        AreaDto dto = new AreaDto(null, "  ", "d", "{\"type\":\"Polygon\",\"coordinates\":[]}");
        ReglasNegocioException ex = assertThrows(ReglasNegocioException.class, () -> useCase.publicarArea(dto));
        assertTrue(ex.getMessage().toLowerCase().contains("título"));
        verify(repository, never()).guardar(any());
    }

    @Test
    void publicarArea_tituloDemasiadoLargo_lanza() {
        AreaDto dto = new AreaDto(null, "a".repeat(151), "d", "{\"type\":\"Polygon\",\"coordinates\":[]}");
        assertThrows(ReglasNegocioException.class, () -> useCase.publicarArea(dto));
    }

    @Test
    void publicarArea_geoJsonNoPolygon_lanza() {
        AreaDto dto = new AreaDto(null, "x", "y", "{\"type\":\"Point\",\"coordinates\":[0,0]}");
        assertThrows(ReglasNegocioException.class, () -> useCase.publicarArea(dto));
    }

    @Test
    void listarParaPoblacion_mapeaTodo() {
        when(repository.obtenerTodas()).thenReturn(List.of(
                new AreaInformativa(1L, "A", "d1", "{}"),
                new AreaInformativa(2L, "B", "d2", "{}")));
        List<AreaDto> out = useCase.listarParaPoblacion();
        assertEquals(2, out.size());
        assertEquals("A", out.get(0).getTitulo());
    }

    @Test
    void darDeBaja_noExiste_lanza() {
        when(repository.existePorId(99L)).thenReturn(false);
        assertThrows(ReglasNegocioException.class, () -> useCase.darDeBajaArea(99L));
        verify(repository, never()).eliminar(any());
    }

    @Test
    void darDeBaja_idInvalido_lanza() {
        assertThrows(ReglasNegocioException.class, () -> useCase.darDeBajaArea(0L));
        assertThrows(ReglasNegocioException.class, () -> useCase.darDeBajaArea(null));
    }

    @Test
    void darDeBaja_ok() {
        when(repository.existePorId(1L)).thenReturn(true);
        useCase.darDeBajaArea(1L);
        verify(repository).eliminar(1L);
    }
}