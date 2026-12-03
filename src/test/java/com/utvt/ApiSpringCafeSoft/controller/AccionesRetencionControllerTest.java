package com.utvt.ApiSpringCafeSoft.controller;

import com.utvt.ApiSpringCafeSoft.dto.AccionRetencionDTO;
import com.utvt.ApiSpringCafeSoft.dto.NuevaAccionRetencionDTO;
import com.utvt.ApiSpringCafeSoft.dto.ResumenAccionesDTO;
import com.utvt.ApiSpringCafeSoft.service.RetencionService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias del AccionesRetencionController (HU-081).
 * Se mockea RetencionService para no depender de base de datos.
 */
@ExtendWith(MockitoExtension.class)
class AccionesRetencionControllerTest {

    @Mock  private RetencionService service;
    @InjectMocks private AccionesRetencionController controller;

    private final LocalDateTime ahora = LocalDateTime.now();

    // ── resumen ──────────────────────────────────────────────

    @Test
    void resumen_devuelve200ConLista() {
        List<ResumenAccionesDTO> esperado = List.of(
            new ResumenAccionesDTO(1L, 2L, 1L, ahora)
        );
        when(service.resumen()).thenReturn(esperado);

        ResponseEntity<List<ResumenAccionesDTO>> respuesta = controller.resumen();

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(esperado, respuesta.getBody());
        verify(service).resumen();
    }

    @Test
    void resumen_sinDatos_devuelve200ConListaVacia() {
        when(service.resumen()).thenReturn(List.of());

        ResponseEntity<List<ResumenAccionesDTO>> respuesta = controller.resumen();

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertTrue(respuesta.getBody().isEmpty());
    }

    // ── listar ───────────────────────────────────────────────

    @Test
    void listar_devuelve200ConAcciones() {
        AccionRetencionDTO accion = new AccionRetencionDTO(
            10L, 1L, "LLAMADA", "Ana", ahora, "Llamar mañana", false, null);
        when(service.listar(1L)).thenReturn(List.of(accion));

        ResponseEntity<List<AccionRetencionDTO>> respuesta = controller.listar(1L);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(1, respuesta.getBody().size());
        assertEquals("LLAMADA", respuesta.getBody().get(0).tipo());
        verify(service).listar(1L);
    }

    @Test
    void listar_delegaCorrectamenteElClienteId() {
        when(service.listar(42L)).thenReturn(List.of());

        controller.listar(42L);

        verify(service).listar(42L);
        verify(service, never()).listar(1L);
    }

    // ── registrar ────────────────────────────────────────────

    @Test
    void registrar_devuelve200ConAccionCreada() {
        NuevaAccionRetencionDTO solicitud = new NuevaAccionRetencionDTO(
            "VISITA", "Carlos", ahora, "Visita programada");
        AccionRetencionDTO esperado = new AccionRetencionDTO(
            5L, 1L, "VISITA", "Carlos", ahora, "Visita programada", false, null);
        when(service.registrar(1L, solicitud)).thenReturn(esperado);

        ResponseEntity<AccionRetencionDTO> respuesta = controller.registrar(1L, solicitud);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals("VISITA", respuesta.getBody().tipo());
        assertFalse(respuesta.getBody().atendida());
        verify(service).registrar(1L, solicitud);
    }

    // ── atender ──────────────────────────────────────────────

    @Test
    void atender_devuelve200ConAccionAtendida() {
        AccionRetencionDTO esperado = new AccionRetencionDTO(
            10L, 1L, "LLAMADA", "Ana", ahora, "Llamar", true, ahora);
        when(service.atender(1L, 10L)).thenReturn(esperado);

        ResponseEntity<AccionRetencionDTO> respuesta = controller.atender(1L, 10L);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertTrue(respuesta.getBody().atendida());
        assertNotNull(respuesta.getBody().fechaAtencion());
        verify(service).atender(1L, 10L);
    }

    @Test
    void atender_delegaCorrectamenteLosIds() {
        AccionRetencionDTO esperado = new AccionRetencionDTO(
            20L, 7L, "PROMOCION", "Luis", ahora, null, true, ahora);
        when(service.atender(7L, 20L)).thenReturn(esperado);

        controller.atender(7L, 20L);

        verify(service).atender(7L, 20L);
    }
}
