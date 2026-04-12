package com.example.demo.avanzado;

import com.example.demo.model.Producto;
import com.example.demo.repository.VentaItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CrossSellingAI {

    @Autowired
    private VentaItemRepository ventaItemRepository;

    public Producto recomendarProducto(Long productoId) {
        return ventaItemRepository.findMostFrequentCrossSellingProduct(productoId);
    }
}
