package com.example.demo.controller;

import com.example.demo.dto.VentaDashboardDTO;
import com.example.demo.model.Venta;
import com.example.demo.service.ReporteService;
import com.example.demo.service.VentaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ventas")
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
public class VentaController {

    private final VentaService ventaService;
    private final ReporteService reporteService;

    @GetMapping
    public ResponseEntity<List<Venta>> getAllVentas() {
        return ResponseEntity.ok(ventaService.getAllVentas());
    }

    @PostMapping
    public ResponseEntity<?> registrarVenta(@RequestBody Venta venta) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(ventaService.registrarVenta(venta));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/dashboard")
    public ResponseEntity<List<VentaDashboardDTO>> getDashboardVentas() {
        return ResponseEntity.ok(ventaService.getVentasAgrupadasPorDia());
    }

    @GetMapping("/{id}/reporte/word")
    public ResponseEntity<byte[]> descargarReporteWord(@PathVariable("id") String id) {
        try {
            Venta venta = ventaService.getVentaById(id);
            byte[] file = reporteService.generarReporteWord(venta);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType
                    .parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document"));
            headers.setContentDispositionFormData("attachment", "Reporte_Venta_" + id + ".docx");

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(file);
        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}/reporte/pdf")
    public ResponseEntity<byte[]> descargarReportePdf(@PathVariable("id") String id) {
        try {
            Venta venta = ventaService.getVentaById(id);
            byte[] file = reporteService.generarReportePdf(venta);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "Factura_Venta_" + id + ".pdf");

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(file);
        } catch (RuntimeException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/clear")
    public ResponseEntity<?> clearVentas() {
        ventaService.clearVentas();
        return ResponseEntity.ok().build();
    }
}
