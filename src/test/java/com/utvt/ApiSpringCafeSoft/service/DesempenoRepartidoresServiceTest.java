package com.utvt.ApiSpringCafeSoft.service;

import com.utvt.ApiSpringCafeSoft.dto.DesempenoRepartidorDTO;
import com.utvt.ApiSpringCafeSoft.dto.DesempenoRepartidoresDTO;
import com.utvt.ApiSpringCafeSoft.model.Sucursal;
import com.utvt.ApiSpringCafeSoft.model.Usuario;
import com.utvt.ApiSpringCafeSoft.repository.EntregaPedidoRepository;
import com.utvt.ApiSpringCafeSoft.repository.UsuarioRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DesempenoRepartidoresServiceTest {

    @Mock
    private EntregaPedidoRepository entregaPedidoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private DesempenoRepartidoresService service;

    @AfterEach
    void limpiarSeguridad() {
        SecurityContextHolder.clearContext();
    }

    private void autenticarAdministrador() {
        var autenticacion = new UsernamePasswordAuthenticationToken(
            "admin@cafesoft.com",
            "token",
            List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
        );
        SecurityContextHolder.getContext().setAuthentication(autenticacion);
    }

    private Usuario crearAdministrador() {
        Sucursal sucursal = new Sucursal();
        sucursal.setId(7L);
        sucursal.setNombre("Sucursal Central");

        Usuario admin = new Usuario();
        admin.setId(1L);
        admin.setEmail("admin@cafesoft.com");
        admin.setNombre("Administrador");
        admin.setSucursal(sucursal);

        return admin;
    }

    @Test
    void obtenerDesempeno_ordenaCorrectamenteLosDosRankings() {

        autenticarAdministrador();

        when(usuarioRepository.findByEmail("admin@cafesoft.com"))
            .thenReturn(Optional.of(crearAdministrador()));

        when(entregaPedidoRepository.obtenerDesempenoPorSucursalYPeriodo(
                eq(7L), any(LocalDateTime.class), any(LocalDateTime.class)))
            .thenReturn(List.of(
                new DesempenoRepartidorDTO(1L, "Ana",   3L, 150.0),
                new DesempenoRepartidorDTO(2L, "Bruno", 5L, 100.0),
                new DesempenoRepartidorDTO(3L, "Carla", 3L, 200.0),
                new DesempenoRepartidorDTO(4L, "Aaron", 3L, 200.0)
            ));

        DesempenoRepartidoresDTO resultado =
            service.obtenerDesempenoRepartidores("mes", null, null);

        assertEquals(7L, resultado.getSucursalId());
        assertEquals("Sucursal Central", resultado.getSucursalNombre());
        assertEquals(14L, resultado.getTotalVentas());
        assertEquals(650.0, resultado.getMontoTotal(), 0.001);

        // Ranking por cantidad de ventas
        List<DesempenoRepartidorDTO> ventas = resultado.getRankingVentas();
        assertEquals(4, ventas.size());
        assertEquals("Bruno", ventas.get(0).getNombre());

        // Ranking por monto cobrado
        List<DesempenoRepartidorDTO> monto = resultado.getRankingMonto();
        assertEquals(4, monto.size());
        // Aaron y Carla empatan en monto (200), desempate por ventas: empate también (3)
        // → desempate alfabético: Aaron < Carla
        assertEquals("Aaron", monto.get(0).getNombre());

        // Posiciones consecutivas
        for (int i = 0; i < 4; i++) {
            assertEquals(i + 1, ventas.get(i).getPosicion());
            assertEquals(i + 1, monto.get(i).getPosicion());
        }

        verify(entregaPedidoRepository)
            .obtenerDesempenoPorSucursalYPeriodo(eq(7L),
                any(LocalDateTime.class), any(LocalDateTime.class));
    }

    @Test
    void obtenerDesempeno_sinEntregasDevuelveRankingsVacios() {

        autenticarAdministrador();

        when(usuarioRepository.findByEmail("admin@cafesoft.com"))
            .thenReturn(Optional.of(crearAdministrador()));

        when(entregaPedidoRepository.obtenerDesempenoPorSucursalYPeriodo(
                eq(7L), any(LocalDateTime.class), any(LocalDateTime.class)))
            .thenReturn(List.of());

        DesempenoRepartidoresDTO resultado =
            service.obtenerDesempenoRepartidores("mes", null, null);

        assertTrue(resultado.getRankingVentas().isEmpty());
        assertTrue(resultado.getRankingMonto().isEmpty());
        assertEquals(0L, resultado.getTotalVentas());
        assertEquals(0.0, resultado.getMontoTotal(), 0.001);
    }

    @Test
    void obtenerDesempeno_sinAutenticacionLanzaExcepcion() {

        SecurityContextHolder.clearContext();

        assertThrows(
            IllegalStateException.class,
            () -> service.obtenerDesempenoRepartidores("mes", null, null)
        );

        verifyNoInteractions(usuarioRepository);
        verifyNoInteractions(entregaPedidoRepository);
    }

    @Test
    void obtenerDesempeno_usuarioSinSucursalLanzaExcepcion() {

        autenticarAdministrador();

        Usuario admin = crearAdministrador();
        admin.setSucursal(null);

        when(usuarioRepository.findByEmail("admin@cafesoft.com"))
            .thenReturn(Optional.of(admin));

        assertThrows(
            IllegalArgumentException.class,
            () -> service.obtenerDesempenoRepartidores("mes", null, null)
        );

        verifyNoInteractions(entregaPedidoRepository);
    }

    @Test
    void obtenerDesempeno_usuarioNoEncontradoLanzaExcepcion() {

        autenticarAdministrador();

        when(usuarioRepository.findByEmail("admin@cafesoft.com"))
            .thenReturn(Optional.empty());

        assertThrows(
            IllegalStateException.class,
            () -> service.obtenerDesempenoRepartidores("mes", null, null)
        );

        verifyNoInteractions(entregaPedidoRepository);
    }

    @Test
    void obtenerDesempeno_periodoHoy_funcionaCorrectamente() {

        autenticarAdministrador();

        when(usuarioRepository.findByEmail("admin@cafesoft.com"))
            .thenReturn(Optional.of(crearAdministrador()));

        when(entregaPedidoRepository.obtenerDesempenoPorSucursalYPeriodo(
                eq(7L), any(LocalDateTime.class), any(LocalDateTime.class)))
            .thenReturn(List.of(
                new DesempenoRepartidorDTO(1L, "Ana", 2L, 80.0)
            ));

        DesempenoRepartidoresDTO resultado =
            service.obtenerDesempenoRepartidores("hoy", null, null);

        assertNotNull(resultado);
        assertEquals(1, resultado.getRankingVentas().size());
        assertEquals("Hoy", resultado.getPeriodoEtiqueta());
    }

    @Test
    void obtenerDesempeno_periodoPersonalizado_usaFechasProvistas() {

        autenticarAdministrador();

        when(usuarioRepository.findByEmail("admin@cafesoft.com"))
            .thenReturn(Optional.of(crearAdministrador()));

        when(entregaPedidoRepository.obtenerDesempenoPorSucursalYPeriodo(
                eq(7L), any(LocalDateTime.class), any(LocalDateTime.class)))
            .thenReturn(List.of());

        DesempenoRepartidoresDTO resultado =
            service.obtenerDesempenoRepartidores("personalizado", "2026-01-01", "2026-01-31");

        assertNotNull(resultado);
        assertEquals("2026-01-01 al 2026-01-31", resultado.getPeriodoEtiqueta());
    }
}
