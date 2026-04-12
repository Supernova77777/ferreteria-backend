package com.example.demo.avanzado;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
public class AIController {

    private final LinearRegressionAI linearRegressionAI;

    @GetMapping("/stock-predict/{productoId}")
    public ResponseEntity<?> predictStock(@PathVariable("productoId") Long productoId) {
        try {
            String prediction = linearRegressionAI.predictStockExhaustion(productoId);
            return ResponseEntity.ok(Map.of("mensaje", prediction));
        } catch(Exception e) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
        }
    }
}
