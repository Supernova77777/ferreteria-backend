package com.example.demo.avanzado;

import com.example.demo.model.Producto;
import com.example.demo.repository.VentaItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CrossSellingAI {

    @Autowired
    private VentaItemRepository ventaItemRepository;

    public Producto recomendarProducto(Long productoId) {
        List<Producto> products = ventaItemRepository.findMostFrequentCrossSellingProducts(productoId, PageRequest.of(0, 1));
        return products.isEmpty() ? null : products.get(0);
    }
}
