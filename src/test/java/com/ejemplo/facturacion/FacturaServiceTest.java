package com.ejemplo.facturacion;

import com.ejemplo.facturacion.services.FacturaService;
import com.ejemplo.facturacion.valueobjects.Articulo;
import com.ejemplo.facturacion.valueobjects.Factura;
import com.ejemplo.facturacion.valueobjects.Orden;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class FacturaServiceTest {

    @Autowired
    private FacturaService facturaService;

    private Orden ordenPrueba;

    @BeforeEach
    void setUp() {
        Articulo articulo1 = new Articulo("PANTALON", 2, new BigDecimal("4.55"));
        Articulo articulo2 = new Articulo("CAMISA",   3, new BigDecimal("7.88"));
        ordenPrueba = new Orden(1L, "egarza", null, List.of(articulo1, articulo2));
        // Limpia el mapa entre pruebas
        facturaService.getFacturas().clear();
    }

    // ── V1: generarFactura ────────────────────────────────────────────────────

    @Test
    void generarFactura_retornaFacturaConId() throws InterruptedException {
        Factura factura = facturaService.generarFactura(ordenPrueba);
        assertNotNull(factura.getId());
    }

    @Test
    void generarFactura_calculaSubtotalCorrecto() throws InterruptedException {
        // (2 * 4.55) + (3 * 7.88) = 9.10 + 23.64 = 32.74
        Factura factura = facturaService.generarFactura(ordenPrueba);
        assertEquals(new BigDecimal("32.74"), factura.getSubtotal());
    }

    @Test
    void generarFactura_calculaIvaCorrecto() throws InterruptedException {
        // 32.74 * 0.16 = 5.24 (con RoundingMode.UP)
        Factura factura = facturaService.generarFactura(ordenPrueba);
        assertEquals(new BigDecimal("5.24"), factura.getIva());
    }

    @Test
    void generarFactura_calculaTotalCorrecto() throws InterruptedException {
        // 32.74 + 5.24 = 37.98
        Factura factura = facturaService.generarFactura(ordenPrueba);
        assertEquals(new BigDecimal("37.98"), factura.getTotal());
    }

    @Test
    void generarFactura_articulosCorrectos() throws InterruptedException {
        Factura factura = facturaService.generarFactura(ordenPrueba);
        assertEquals(2, factura.getArticulos().size());
    }

    // ── V2: iniciarFacturaAsincrona ───────────────────────────────────────────

    @Test
    void iniciarFacturaAsincrona_retornaIdValido() throws InterruptedException {
        String id = facturaService.iniciarFacturaAsincrona(ordenPrueba);
        assertNotNull(id);
        assertFalse(id.isEmpty());
    }

    @Test
    void iniciarFacturaAsincrona_registraIdEnMapa() throws InterruptedException {
        String id = facturaService.iniciarFacturaAsincrona(ordenPrueba);
        assertTrue(facturaService.getFacturas().containsKey(id));
    }

    // ── V2: obtenerFacturaAsincrona ───────────────────────────────────────────

    @Test
    void obtenerFacturaAsincrona_retornaEmptyMientrasEnProceso() throws InterruptedException {
        String id = facturaService.iniciarFacturaAsincrona(ordenPrueba);
        Optional<Factura> resultado = facturaService.obtenerFacturaAsincrona(id);
        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
    }

    @Test
    void obtenerFacturaAsincrona_retornaNullSiIdNoExiste() {
        Optional<Factura> resultado = facturaService.obtenerFacturaAsincrona("id-inexistente");
        assertNull(resultado);
    }

    @Test
    void obtenerFacturaAsincrona_retornaFacturaCuandoTermina()
            throws InterruptedException {
        String id = facturaService.iniciarFacturaAsincrona(ordenPrueba);
        // Espera que el hilo asíncrono termine (5 seg del sleep + margen)
        TimeUnit.SECONDS.sleep(7);
        Optional<Factura> resultado = facturaService.obtenerFacturaAsincrona(id);
        assertNotNull(resultado);
        assertTrue(resultado.isPresent());
        assertEquals(id, resultado.get().getId());
    }
}