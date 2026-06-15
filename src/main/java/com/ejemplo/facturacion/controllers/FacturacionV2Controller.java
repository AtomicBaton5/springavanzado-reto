package com.ejemplo.facturacion.controllers;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.ejemplo.facturacion.services.FacturaService;
import com.ejemplo.facturacion.valueobjects.Factura;
import com.ejemplo.facturacion.valueobjects.Orden;

@RestController
public class FacturacionV2Controller {

    @Autowired
    FacturaService facturaService;

    // ── POST /v2/factura ──────────────────────────────────────────────────────
    // Inicia la generación asíncrona y retorna 202 Accepted + Location header
    @PostMapping("/v2/factura")
    public ResponseEntity<String> calcularFactura(@RequestBody Orden orden)
            throws InterruptedException {

        String idFactura = facturaService.iniciarFacturaAsincrona(orden);

        HttpHeaders headers = new HttpHeaders();
        headers.add("Location", "/v2/factura/" + idFactura);

        return new ResponseEntity<>(idFactura, headers, HttpStatus.ACCEPTED);
    }

    // ── GET /v2/factura/{idFactura} ───────────────────────────────────────────
    // 200 → factura lista
    // 204 → aún en proceso
    // 404 → ID no existe
    @GetMapping("/v2/factura/{idFactura}")
    public ResponseEntity<Factura> buscarFactura(@PathVariable String idFactura) {

        Optional<Factura> resultado = facturaService.obtenerFacturaAsincrona(idFactura);

        // ID no existe → 404
        if (resultado == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        // ID existe pero factura aún en proceso → 204
        if (resultado.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }

        // Factura lista → 200 + JSON
        return new ResponseEntity<>(resultado.get(), HttpStatus.OK);
    }
}