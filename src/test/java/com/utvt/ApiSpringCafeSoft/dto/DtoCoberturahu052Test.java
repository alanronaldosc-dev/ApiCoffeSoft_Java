package com.utvt.ApiSpringCafeSoft.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Cubre los getters/setters de PrediccionProductosDTO y ClienteRutaDTO
 * introducidos en HU-052 (Sonar los cuenta como líneas sin cobertura).
 */
class DtoCoberturahu052Test {

    // ── PrediccionProductosDTO ───────────────────────────────

    @Test
    void prediccionProductosDTO_gettersSetters() {
        PrediccionProductosDTO dto = new PrediccionProductosDTO();
        LocalDateTime ahora = LocalDateTime.now();

        dto.setHorizonteDias(7);
        dto.setHistorialDias(28);
        dto.setEsEstimacion(true);
        dto.setMetodo("promedio_movil");
        dto.setSucursalNombre("Bonafont");
        dto.setGeneradoEn(ahora);

        PrediccionProductosDTO.Producto p = new PrediccionProductosDTO.Producto(
            1L, "Garrafón 20L", 100L, 25L);
        dto.setMasVendidos(List.of(p));
        dto.setMenosVendidos(List.of(p));

        assertEquals(7,              dto.getHorizonteDias());
        assertEquals(28,             dto.getHistorialDias());
        assertTrue(                  dto.isEsEstimacion());
        assertEquals("promedio_movil", dto.getMetodo());
        assertEquals("Bonafont",     dto.getSucursalNombre());
        assertEquals(ahora,          dto.getGeneradoEn());
        assertEquals(1,              dto.getMasVendidos().size());
        assertEquals(1,              dto.getMenosVendidos().size());
    }

    @Test
    void prediccionProductosDTO_productoGettersSetters() {
        PrediccionProductosDTO.Producto p = new PrediccionProductosDTO.Producto();
        p.setProductoId(5L);
        p.setNombre("Agua 500ml");
        p.setUnidadesHistoricas(50L);
        p.setUnidadesEstimadas(10L);

        assertEquals(5L,          p.getProductoId());
        assertEquals("Agua 500ml", p.getNombre());
        assertEquals(50L,          p.getUnidadesHistoricas());
        assertEquals(10L,          p.getUnidadesEstimadas());
    }

    // ── ClienteRutaDTO ───────────────────────────────────────

    @Test
    void clienteRutaDTO_gettersSetters() {
        ClienteRutaDTO dto = new ClienteRutaDTO();

        dto.setId(10L);
        dto.setNombre("Pedro");
        dto.setDomicilio("Calle 5");
        dto.setLinkGoogleMaps("https://maps.app.goo.gl/xyz");
        dto.setDiasReparto("Lunes,Miércoles");
        dto.setPrecioPorGarrafon(20.0);
        dto.setOrdenEnRuta(3);

        ClienteRutaDTO.ProductoResumen prod = new ClienteRutaDTO.ProductoResumen(2L, "Garrafón");
        dto.setGarrafonPreferencia(prod);

        ClienteRutaDTO.RutaResumen ruta = new ClienteRutaDTO.RutaResumen(7L);
        dto.setRuta(ruta);

        assertEquals(10L,              dto.getId());
        assertEquals("Pedro",          dto.getNombre());
        assertEquals("Calle 5",        dto.getDomicilio());
        assertNotNull(                 dto.getLinkGoogleMaps());
        assertEquals("Lunes,Miércoles", dto.getDiasReparto());
        assertEquals(20.0,             dto.getPrecioPorGarrafon(), 0.001);
        assertEquals(3,                dto.getOrdenEnRuta());
        assertEquals(2L,               dto.getGarrafonPreferencia().getId());
        assertEquals("Garrafón",       dto.getGarrafonPreferencia().getNombre());
        assertEquals(7L,               dto.getRuta().getId());
    }

    @Test
    void clienteRutaDTO_productoResumen_setters() {
        ClienteRutaDTO.ProductoResumen prod = new ClienteRutaDTO.ProductoResumen();
        prod.setId(3L);
        prod.setNombre("Botella 1L");

        assertEquals(3L,         prod.getId());
        assertEquals("Botella 1L", prod.getNombre());
    }

    @Test
    void clienteRutaDTO_rutaResumen_setter() {
        ClienteRutaDTO.RutaResumen ruta = new ClienteRutaDTO.RutaResumen();
        ruta.setId(99L);

        assertEquals(99L, ruta.getId());
    }
}
