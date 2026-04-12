package com.example.demo.service;

import com.example.demo.model.Producto;
import com.example.demo.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;

    public List<Producto> findAll() {
        return productoRepository.findAll();
    }

    public Optional<Producto> findById(Long id) {
        return productoRepository.findById(id);
    }

    // Buscador Optimizado en el servidor
    public List<Producto> searchProductos(String termino) {
        if (termino == null || termino.trim().isEmpty()) {
            return List.of(); // O return findAll(), pero mejor evitar colapsar si esta vacio
        }
        return productoRepository.findByNameContainingIgnoreCaseOrCodigoContainingIgnoreCase(termino, termino);
    }

    @Transactional
    public Producto save(Producto producto) {
        if (productoRepository.existsByCodigo(producto.getCodigo())) {
            throw new RuntimeException("El código de producto ya existe.");
        }

        // Logica para rellenar huecos en los IDs
        Long nextId = productoRepository.findFirstAvailableId();
        if (nextId == null) {
            nextId = 1L;
        }
        producto.setId(nextId);

        if (producto.getFechaCompra() == null) {
            producto.setFechaCompra(LocalDate.now());
        }

        return productoRepository.save(producto);
    }

    @Transactional
    public Producto update(Long id, Producto productoDetalles) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado id: " + id));

        if (!producto.getCodigo().equals(productoDetalles.getCodigo())
                && productoRepository.existsByCodigo(productoDetalles.getCodigo())) {
            throw new RuntimeException("El nuevo código de producto ya existe.");
        }

        producto.setCodigo(productoDetalles.getCodigo());
        producto.setName(productoDetalles.getName());
        producto.setMarca(productoDetalles.getMarca());
        producto.setStock(productoDetalles.getStock());
        producto.setPrice(productoDetalles.getPrice());
        producto.setFechaCompra(productoDetalles.getFechaCompra());
        producto.setUnidadEntrada(productoDetalles.getUnidadEntrada());

        return productoRepository.save(producto);
    }

    @Transactional
    public void delete(Long id) {
        productoRepository.deleteById(id);
    }
}
