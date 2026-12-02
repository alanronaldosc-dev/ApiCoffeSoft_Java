package com.utvt.ApiSpringCafeSoft.controller;

import com.utvt.ApiSpringCafeSoft.dto.ProductoMasVendidoDTO;
import com.utvt.ApiSpringCafeSoft.dto.ReporteVentasDTO;
import com.utvt.ApiSpringCafeSoft.service.VentaService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Pruebas de las ramas de éxito y error de los endpoints nuevos de HU-050. */
@ExtendWith(MockitoExtension.class)
class VentaControllerHu050CoverageTest {

    @Mock
    private VentaService ventaService;

    @InjectMocks
    private VentaController controller;

    @Test
    void reportePorPeriodoDevuelve200YDelega() {
        ReporteVentasDTO esperado = new ReporteVentasDTO();

        when(ventaService.obtenerReporteVentas("mes"))
            .thenReturn(esperado);

        ResponseEntity<ReporteVentasDTO> respuesta =
            controller.obtenerReporteVentas("mes");

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertSame(esperado, respuesta.getBody());
        verify(ventaService).obtenerReporteVentas("mes");
    }

    @Test
    void reportePorPeriodoHoyDevuelve200() {
        ReporteVentasDTO esperado = new ReporteVentasDTO();

        when(ventaService.obtenerReporteVentas("hoy"))
            .thenReturn(esperado);

        ResponseEntity<ReporteVentasDTO> respuesta =
            controller.obtenerReporteVentas("hoy");

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertSame(esperado, respuesta.getBody());
        verify(ventaService).obtenerReporteVentas("hoy");
    }

    @Test
    void topProductosDevuelve200YLista() {
        List<ProductoMasVendidoDTO> esperado = List.of(
            new ProductoMasVendidoDTO(5L, "Café", 8L, 240.0)
        );

        when(ventaService.obtenerProductosMasVendidos("semana"))
            .thenReturn(esperado);

        ResponseEntity<List<ProductoMasVendidoDTO>> respuesta =
            controller.obtenerProductosMasVendidos("semana");

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertSame(esperado, respuesta.getBody());
        verify(ventaService).obtenerProductosMasVendidos("semana");
    }

    @Test
    void topProductosPorPeriodoMesDevuelve200() {
        List<ProductoMasVendidoDTO> esperado = List.of(
            new ProductoMasVendidoDTO(1L, "Café Americano", 20L, 500.0),
            new ProductoMasVendidoDTO(2L, "Café Latte",     15L, 450.0)
        );

        when(ventaService.obtenerProductosMasVendidos("mes"))
            .thenReturn(esperado);

        ResponseEntity<List<ProductoMasVendidoDTO>> respuesta =
            controller.obtenerProductosMasVendidos("mes");

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(2, respuesta.getBody().size());
        verify(ventaService).obtenerProductosMasVendidos("mes");
    }
}
