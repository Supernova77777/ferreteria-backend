package com.example.demo.controller;

import com.example.demo.avanzado.CrossSellingAI;
import com.example.demo.model.Producto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController("apiAIController")
@RequestMapping("/api/ai")
@CrossOrigin(origins = "*") // Para permitir peticiones del frontend
public class AIController {

    @Autowired
    private CrossSellingAI crossSellingAI;

    @GetMapping("/cross-selling/{productoId}")
    public ResponseEntity<Producto> recomendarProducto(@PathVariable Long productoId) {
        Producto productoRecomendado = crossSellingAI.recomendarProducto(productoId);
        if (productoRecomendado != null) {
            return ResponseEntity.ok(productoRecomendado);
        }
        return ResponseEntity.notFound().build();
    }
}
