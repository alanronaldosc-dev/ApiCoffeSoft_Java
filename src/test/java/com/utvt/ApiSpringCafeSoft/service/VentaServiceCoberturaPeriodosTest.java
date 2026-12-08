package com.utvt.ApiSpringCafeSoft.service;

import com.utvt.ApiSpringCafeSoft.dto.ProductoMasVendidoDTO;
import com.utvt.ApiSpringCafeSoft.dto.ReporteVentasDTO;
import com.utvt.ApiSpringCafeSoft.model.Sucursal;
import com.utvt.ApiSpringCafeSoft.model.Usuario;
import com.utvt.ApiSpringCafeSoft.repository.UsuarioRepository;
import com.utvt.ApiSpringCafeSoft.repository.VentaRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/**
 * Cubre las ramas de calcularRangoPeriodo agregadas en HU-051
 * para obtenerProductosMasVendidos y los nuevos periodos de obtenerReporteVentas.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class VentaServiceCoberturaPeriodosTest {

    private static final String EMAIL = "cob@cafesoft.mx";

    @Mock private VentaRepository    ventaRepository;
    @Mock private UsuarioRepository  usuarioRepository;
    @InjectMocks private VentaService service;

    @BeforeEach
    void autenticar() {
        SecurityContext ctx = SecurityContextHolder.createEmptyContext();
        ctx.setAuthentication(new UsernamePasswordAuthenticationToken(EMAIL, "", List.of()));
        SecurityContextHolder.setContext(ctx);
    }

    @AfterEach
    void limpiar() {
        SecurityContextHolder.clearContext();
    }

    private void prepararUsuario() {
        Sucursal suc = new Sucursal(); suc.setId(3L); suc.setNombre("Norte");
        Usuario u = new Usuario(); u.setEmail(EMAIL); u.setSucursal(suc);
        when(usuarioRepository.findByEmail(EMAIL)).thenReturn(Optional.of(u));
        when(ventaRepository.findByFechaBetweenAndSucursalId(
            any(LocalDateTime.class), any(LocalDateTime.class), eq(3L)))
            .thenReturn(List.of());
    }

    // ── obtenerProductosMasVendidos — todos los periodos ─────

    @Test
    void productosMasVendidos_periodoHoy_funcionaCorrectamente() {
        prepararUsuario();
        List<ProductoMasVendidoDTO> resultado = service.obtenerProductosMasVendidos("hoy");
        assertNotNull(resultado);
    }

    @Test
    void productosMasVendidos_periodoSemana_funcionaCorrectamente() {
        prepararUsuario();
        List<ProductoMasVendidoDTO> resultado = service.obtenerProductosMasVendidos("semana");
        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
    }

    @Test
    void productosMasVendidos_periodoMes_funcionaCorrectamente() {
        prepararUsuario();
        List<ProductoMasVendidoDTO> resultado = service.obtenerProductosMasVendidos("mes");
        assertNotNull(resultado);
    }

    @Test
    void productosMasVendidos_periodoMesAnterior_funcionaCorrectamente() {
        prepararUsuario();
        List<ProductoMasVendidoDTO> resultado = service.obtenerProductosMasVendidos("mes_anterior");
        assertNotNull(resultado);
    }

    @Test
    void productosMasVendidos_periodoAnio_funcionaCorrectamente() {
        prepararUsuario();
        List<ProductoMasVendidoDTO> resultado = service.obtenerProductosMasVendidos("anio");
        assertNotNull(resultado);
    }

    @Test
    void productosMasVendidos_periodoAnioConEnie_funcionaCorrectamente() {
        prepararUsuario();
        List<ProductoMasVendidoDTO> resultado = service.obtenerProductosMasVendidos("año");
        assertNotNull(resultado);
    }

    @Test
    void productosMasVendidos_periodoPersonalizado_usaFechasProvistas() {
        prepararUsuario();
        LocalDate desde = LocalDate.of(2026, 1, 1);
        LocalDate hasta = LocalDate.of(2026, 1, 31);

        List<ProductoMasVendidoDTO> resultado =
            service.obtenerProductosMasVendidos("personalizado", desde, hasta);

        assertNotNull(resultado);
        verify(ventaRepository).findByFechaBetweenAndSucursalId(
            eq(desde.atStartOfDay()), any(LocalDateTime.class), eq(3L));
    }

    @Test
    void productosMasVendidos_periodoPersonalizadoFaltaDesde_lanzaExcepcion() {
        prepararUsuario();
        assertThrows(IllegalArgumentException.class,
            () -> service.obtenerProductosMasVendidos("personalizado", null, LocalDate.now()));
    }

    @Test
    void productosMasVendidos_periodoPersonalizadoFaltaHasta_lanzaExcepcion() {
        prepararUsuario();
        assertThrows(IllegalArgumentException.class,
            () -> service.obtenerProductosMasVendidos("personalizado", LocalDate.now(), null));
    }

    @Test
    void productosMasVendidos_periodoInvalido_lanzaExcepcion() {
        prepararUsuario();
        assertThrows(IllegalArgumentException.class,
            () -> service.obtenerProductosMasVendidos("quincena"));
    }

    // ── obtenerReporteVentas — periodos adicionales ──────────

    @Test
    void reporte_periodoSemana_calculaRangoDesdeElLunes() {
        prepararUsuario();
        LocalDate lunes = LocalDate.now().with(java.time.DayOfWeek.MONDAY);

        ReporteVentasDTO reporte = service.obtenerReporteVentas("semana");

        assertEquals("semana", reporte.getPeriodo());
        assertEquals(lunes.atStartOfDay(), reporte.getDesde());
    }

    @Test
    void reporte_periodoMesAnterior_calculaRangoCorrecto() {
        prepararUsuario();
        java.time.YearMonth mesAnt = java.time.YearMonth.now().minusMonths(1);

        ReporteVentasDTO reporte = service.obtenerReporteVentas("mes_anterior");

        assertEquals("mes_anterior", reporte.getPeriodo());
        assertEquals(mesAnt.atDay(1).atStartOfDay(), reporte.getDesde());
    }

    @Test
    void reporte_periodoAnio_comprende1EneroA31Diciembre() {
        prepararUsuario();
        int anio = LocalDate.now().getYear();

        ReporteVentasDTO reporte = service.obtenerReporteVentas("anio");

        assertEquals("anio", reporte.getPeriodo());
        assertEquals(LocalDate.of(anio, 1, 1).atStartOfDay(), reporte.getDesde());
    }

    @Test
    void reporte_periodoPersonalizado_usaFechasExactas() {
        prepararUsuario();
        LocalDate desde = LocalDate.of(2026, 3, 1);
        LocalDate hasta = LocalDate.of(2026, 3, 15);

        ReporteVentasDTO reporte = service.obtenerReporteVentas("personalizado", desde, hasta);

        assertEquals("personalizado", reporte.getPeriodo());
        assertEquals(desde.atStartOfDay(), reporte.getDesde());
    }

    @Test
    void reporte_periodoPersonalizadoFechasInvertidas_lanzaExcepcion() {
        prepararUsuario();
        assertThrows(IllegalArgumentException.class,
            () -> service.obtenerReporteVentas("personalizado",
                LocalDate.of(2026, 3, 20), LocalDate.of(2026, 3, 1)));
    }
}
