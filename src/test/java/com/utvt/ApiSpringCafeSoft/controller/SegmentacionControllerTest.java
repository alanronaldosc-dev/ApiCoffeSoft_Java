package com.utvt.ApiSpringCafeSoft.controller;

import com.utvt.ApiSpringCafeSoft.service.SegmentacionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** HU-052: cobertura del SegmentacionController incluyendo el endpoint /riesgo. */
@ExtendWith(MockitoExtension.class)
class SegmentacionControllerTest {

    @Mock  private SegmentacionService service;
    @InjectMocks private SegmentacionController controller;

    private SegmentacionService.SegmentoCliente segmento(String seg) {
        return new SegmentacionService.SegmentoCliente(
            1L, "Juan", seg, "regla", 3, LocalDate.now(), 5L);
    }

    // ── listar ───────────────────────────────────────────────

    @Test
    void listar_devuelve200ConLista() {
        when(service.listar(null)).thenReturn(List.of(segmento("ACTIVO")));

        ResponseEntity<List<SegmentacionService.SegmentoCliente>> r = controller.listar(null);

        assertEquals(HttpStatus.OK, r.getStatusCode());
        assertEquals(1, r.getBody().size());
        verify(service).listar(null);
    }

    @Test
    void listar_conFiltroSegmento_delegaAlServicio() {
        when(service.listar("DORMIDO")).thenReturn(List.of(segmento("DORMIDO")));

        ResponseEntity<List<SegmentacionService.SegmentoCliente>> r = controller.listar("DORMIDO");

        assertEquals(HttpStatus.OK, r.getStatusCode());
        verify(service).listar("DORMIDO");
    }

    // ── resumen ──────────────────────────────────────────────

    @Test
    void resumen_devuelve200ConResumen() {
        var resumen = new SegmentacionService.Resumen(5, java.util.Map.of("ACTIVO", 3L, "DORMIDO", 2L));
        when(service.resumen()).thenReturn(resumen);

        ResponseEntity<SegmentacionService.Resumen> r = controller.resumen();

        assertEquals(HttpStatus.OK, r.getStatusCode());
        assertEquals(5, r.getBody().total());
        verify(service).resumen();
    }

    // ── cliente ──────────────────────────────────────────────

    @Test
    void cliente_devuelve200ConSegmento() {
        when(service.porCliente(1L)).thenReturn(segmento("POCO_FRECUENTE"));

        ResponseEntity<SegmentacionService.SegmentoCliente> r = controller.cliente(1L);

        assertEquals(HttpStatus.OK, r.getStatusCode());
        assertEquals("POCO_FRECUENTE", r.getBody().segmento());
        verify(service).porCliente(1L);
    }

    @Test
    void cliente_noEncontrado_propagaExcepcion() {
        when(service.porCliente(99L))
            .thenThrow(new ResponseStatusException(
                org.springframework.http.HttpStatus.NOT_FOUND, "Cliente no encontrado"));

        assertThrows(ResponseStatusException.class, () -> controller.cliente(99L));
    }

    // ── riesgo ───────────────────────────────────────────────

    @Test
    void riesgo_devuelve200ConListaDeClientes() {
        var riesgo = new SegmentacionService.ClienteRiesgo(
            1L, "Ana", "ALTO", "Sin compras", 95L, 0.0,
            "5512345678", null,
            java.time.LocalDateTime.now(),
            new SegmentacionService.DatosReferencia(0, null, null, 0, 0, 0));

        when(service.listarRiesgo()).thenReturn(List.of(riesgo));

        ResponseEntity<List<SegmentacionService.ClienteRiesgo>> r = controller.riesgo();

        assertEquals(HttpStatus.OK, r.getStatusCode());
        assertEquals(1, r.getBody().size());
        assertEquals("ALTO", r.getBody().get(0).nivel());
        verify(service).listarRiesgo();
    }

    @Test
    void riesgo_sinClientes_devuelveListaVacia() {
        when(service.listarRiesgo()).thenReturn(List.of());

        ResponseEntity<List<SegmentacionService.ClienteRiesgo>> r = controller.riesgo();

        assertEquals(HttpStatus.OK, r.getStatusCode());
        assertTrue(r.getBody().isEmpty());
    }
}
