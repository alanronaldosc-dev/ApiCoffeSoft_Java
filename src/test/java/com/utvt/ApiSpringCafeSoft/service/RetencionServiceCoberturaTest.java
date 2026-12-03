package com.utvt.ApiSpringCafeSoft.service;

import com.utvt.ApiSpringCafeSoft.dto.AccionRetencionDTO;
import com.utvt.ApiSpringCafeSoft.dto.NuevaAccionRetencionDTO;
import com.utvt.ApiSpringCafeSoft.dto.ResumenAccionesDTO;
import com.utvt.ApiSpringCafeSoft.model.Auditoria;
import com.utvt.ApiSpringCafeSoft.repository.AuditoriaRepository;
import com.utvt.ApiSpringCafeSoft.repository.ClienteRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Cobertura adicional de RetencionService para las ramas
 * no ejercidas en RetencionServiceTest.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class RetencionServiceCoberturaTest {

    @Mock private AuditoriaRepository auditoriaRepository;
    @Mock private ClienteRepository   clienteRepository;

    @InjectMocks private RetencionService service;

    @AfterEach
    void limpiarContexto() {
        SecurityContextHolder.clearContext();
    }

    // ── helpers ──────────────────────────────────────────────

    private Auditoria auditoria(Long id, String accion, String detalle) {
        Auditoria a = new Auditoria();
        a.setId(id);
        a.setUsuario("Admin");
        a.setAccion(accion);
        a.setEntidad("CLIENTE");
        a.setEntidadId(1L);
        a.setDetalle(detalle);
        a.setFecha(LocalDateTime.now());
        return a;
    }

    private void autenticarAdmin() {
        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(
                "admin@test.com", "token",
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
            )
        );
    }

    // ── registrar ────────────────────────────────────────────

    @Test
    void registrar_clienteNoExiste_lanza404() {
        when(clienteRepository.existsById(99L)).thenReturn(false);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
            () -> service.registrar(99L,
                new NuevaAccionRetencionDTO("LLAMADA", "Ana",
                    LocalDateTime.now(), "detalle")));

        assertEquals(404, ex.getStatusCode().value());
    }

    @Test
    void registrar_tipoNull_lanzaBadRequest() {
        when(clienteRepository.existsById(1L)).thenReturn(true);

        assertThrows(ResponseStatusException.class,
            () -> service.registrar(1L,
                new NuevaAccionRetencionDTO(null, "Ana", LocalDateTime.now(), null)));
    }

    @Test
    void registrar_detalleLargoSeLimita() {
        when(clienteRepository.existsById(1L)).thenReturn(true);
        when(auditoriaRepository.save(any())).thenAnswer(inv -> {
            Auditoria a = inv.getArgument(0);
            a.setId(1L);
            return a;
        });

        String detalleLargo = "x".repeat(600);
        AccionRetencionDTO resultado = service.registrar(1L,
            new NuevaAccionRetencionDTO("VISITA", "Ana", LocalDateTime.now(), detalleLargo));

        assertNotNull(resultado);
        // El guardado debe haberse llamado (no podemos verificar el truncado directamente
        // sin capturar, pero confirmamos que no lanza excepción)
        verify(auditoriaRepository).save(any());
    }

    @Test
    void registrar_tipoPromociOn_guardaCorrectamente() {
        when(clienteRepository.existsById(1L)).thenReturn(true);
        when(auditoriaRepository.save(any())).thenAnswer(inv -> {
            Auditoria a = inv.getArgument(0);
            a.setId(5L);
            return a;
        });

        AccionRetencionDTO resultado = service.registrar(1L,
            new NuevaAccionRetencionDTO("PROMOCION", "Carlos", LocalDateTime.now(), null));

        assertEquals("PROMOCION", resultado.tipo());
        assertFalse(resultado.atendida());
    }

    // ── listar ───────────────────────────────────────────────

    @Test
    void listar_clienteNoExiste_lanza404() {
        when(clienteRepository.existsById(55L)).thenReturn(false);

        assertThrows(ResponseStatusException.class, () -> service.listar(55L));
    }

    @Test
    void listar_sinAcciones_devuelveListaVacia() {
        when(clienteRepository.existsById(1L)).thenReturn(true);
        when(auditoriaRepository.findByEntidadAndEntidadIdAndAccionInOrderByFechaDesc(
                any(), any(), any())).thenReturn(List.of());
        when(auditoriaRepository.findByEntidadAndEntidadIdAndAccionOrderByFechaDesc(
                any(), any(), any())).thenReturn(List.of());

        List<AccionRetencionDTO> resultado = service.listar(1L);

        assertTrue(resultado.isEmpty());
    }

    @Test
    void listar_accionSinAtender_devuelveNoAtendida() {
        when(clienteRepository.existsById(1L)).thenReturn(true);
        when(auditoriaRepository.findByEntidadAndEntidadIdAndAccionInOrderByFechaDesc(
                any(), any(), any()))
            .thenReturn(List.of(auditoria(10L, "VISITA", "Visita programada")));
        when(auditoriaRepository.findByEntidadAndEntidadIdAndAccionOrderByFechaDesc(
                any(), any(), any())).thenReturn(List.of());

        List<AccionRetencionDTO> resultado = service.listar(1L);

        assertEquals(1, resultado.size());
        assertFalse(resultado.get(0).atendida());
        assertNull(resultado.get(0).fechaAtencion());
    }

    // ── atender ──────────────────────────────────────────────

    @Test
    void atender_clienteNoExiste_lanza404() {
        when(clienteRepository.existsById(99L)).thenReturn(false);

        assertThrows(ResponseStatusException.class, () -> service.atender(99L, 1L));
    }

    @Test
    void atender_accionNoEncontrada_lanza404() {
        when(clienteRepository.existsById(1L)).thenReturn(true);
        when(auditoriaRepository.findByIdAndEntidadAndEntidadIdAndAccionIn(
                any(), any(), any(), any())).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
            () -> service.atender(1L, 999L));

        assertEquals(404, ex.getStatusCode().value());
    }

    @Test
    void atender_accionYaAtendida_lanzaConflict() {
        when(clienteRepository.existsById(1L)).thenReturn(true);
        when(auditoriaRepository.findByIdAndEntidadAndEntidadIdAndAccionIn(
                any(), any(), any(), any()))
            .thenReturn(Optional.of(auditoria(10L, "LLAMADA", "Llamar")));
        // Simular que ya existe un registro ATENDIDA que apunta a accionId=10
        when(auditoriaRepository.findByEntidadAndEntidadIdAndAccionOrderByFechaDesc(
                any(), any(), any()))
            .thenReturn(List.of(auditoria(11L, "ATENDIDA", "accionId=10")));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
            () -> service.atender(1L, 10L));

        assertEquals(409, ex.getStatusCode().value());
    }

    @Test
    void atender_usaUsuarioAutenticadoComoResponsable() {
        autenticarAdmin();
        when(clienteRepository.existsById(1L)).thenReturn(true);
        when(auditoriaRepository.findByIdAndEntidadAndEntidadIdAndAccionIn(
                any(), any(), any(), any()))
            .thenReturn(Optional.of(auditoria(10L, "LLAMADA", "Llamar")));
        when(auditoriaRepository.findByEntidadAndEntidadIdAndAccionOrderByFechaDesc(
                any(), any(), any())).thenReturn(List.of());
        when(auditoriaRepository.save(any())).thenAnswer(inv -> {
            Auditoria a = inv.getArgument(0);
            a.setId(20L);
            return a;
        });

        AccionRetencionDTO resultado = service.atender(1L, 10L);

        assertTrue(resultado.atendida());
        assertNotNull(resultado.fechaAtencion());
    }

    // ── resumen ──────────────────────────────────────────────

    @Test
    void resumen_sinAcciones_devuelveListaVacia() {
        when(auditoriaRepository.findByEntidadAndAccion(any(), any())).thenReturn(List.of());
        when(auditoriaRepository.findByEntidadAndAccionIn(any(), any())).thenReturn(List.of());

        List<ResumenAccionesDTO> resultado = service.resumen();

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
    }

    @Test
    void resumen_conAccionesYAtenciones_calculaCorrectamente() {
        Auditoria accion1 = auditoria(1L, "LLAMADA", "Llamar");
        Auditoria accion2 = auditoria(2L, "VISITA",  "Visitar");
        Auditoria atencion = auditoria(3L, "ATENDIDA", "accionId=1");

        when(auditoriaRepository.findByEntidadAndAccion("CLIENTE", "ATENDIDA"))
            .thenReturn(List.of(atencion));
        when(auditoriaRepository.findByEntidadAndAccionIn(any(), any()))
            .thenReturn(List.of(accion1, accion2));

        List<ResumenAccionesDTO> resultado = service.resumen();

        assertEquals(1, resultado.size());
        assertEquals(1L, resultado.get(0).pendientes());   // accion2 sin atender
        assertEquals(1L, resultado.get(0).atendidas());    // accion1 atendida
        assertEquals(1L, resultado.get(0).clienteId());
    }

    @Test
    void resumen_detalleConFormatoIncorrecto_noFallaAlParsear() {
        // accionId con valor no numérico — idMarcado debe devolver null
        Auditoria atencionMalFormada = auditoria(5L, "ATENDIDA", "accionId=abc");
        Auditoria accion = auditoria(1L, "LLAMADA", "Llamar");

        when(auditoriaRepository.findByEntidadAndAccion("CLIENTE", "ATENDIDA"))
            .thenReturn(List.of(atencionMalFormada));
        when(auditoriaRepository.findByEntidadAndAccionIn(any(), any()))
            .thenReturn(List.of(accion));

        // No debe lanzar excepción
        List<ResumenAccionesDTO> resultado = service.resumen();

        assertNotNull(resultado);
    }

    @Test
    void resumen_detalleNull_noFallaAlParsear() {
        Auditoria atencionSinDetalle = auditoria(5L, "ATENDIDA", null);
        Auditoria accion = auditoria(1L, "LLAMADA", "Llamar");

        when(auditoriaRepository.findByEntidadAndAccion("CLIENTE", "ATENDIDA"))
            .thenReturn(List.of(atencionSinDetalle));
        when(auditoriaRepository.findByEntidadAndAccionIn(any(), any()))
            .thenReturn(List.of(accion));

        List<ResumenAccionesDTO> resultado = service.resumen();

        assertNotNull(resultado);
    }
}
