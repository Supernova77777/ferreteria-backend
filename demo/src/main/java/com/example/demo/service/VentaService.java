package com.example.demo.service;

import com.example.demo.dto.VentaDashboardDTO;
import com.example.demo.model.Producto;
import com.example.demo.model.Venta;
import com.example.demo.model.VentaItem;
import com.example.demo.repository.ProductoRepository;
import com.example.demo.repository.VentaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VentaService {

    private final VentaRepository ventaRepository;
    private final ProductoRepository productoRepository;

    public List<Venta> getAllVentas() {
        return ventaRepository.findAll();
    }

    public Venta getVentaById(String id) {
        return ventaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Venta no encontrada id: " + id));
    }

    @Transactional
    public Venta registrarVenta(Venta venta) {
        venta.setDate(LocalDateTime.now());

        // Formato ID Venta (Ej. VTA-000001)
        long randomNum = (long) (Math.random() * 1000000);
        venta.setId(String.format("VTA-%06d", randomNum));

        BigDecimal subtotalCalculado = BigDecimal.ZERO;

        for (VentaItem item : venta.getItems()) {
            Producto productoDB = productoRepository.findById(item.getProduct().getId())
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado id: " + item.getProduct().getId()));

            if (productoDB.getStock() < item.getQuantity()) {
                throw new RuntimeException("Stock insuficiente para: " + productoDB.getName());
            }

            // Descontar stock
            productoDB.setStock(productoDB.getStock() - item.getQuantity());
            productoRepository.save(productoDB);

            item.setVenta(venta);
            item.setProduct(productoDB);

            BigDecimal importe = productoDB.getPrice().multiply(new BigDecimal(item.getQuantity()));
            subtotalCalculado = subtotalCalculado.add(importe);
        }

        // Aquí podrías validar que el subtotal y total coinciden con lo eviado por UI,
        // pero preferible re-calcular en backend por seguridad.
        venta.setSubtotal(subtotalCalculado);

        // Supongamos 0 IVA por simplicidad de ferreteria o usar un cálculo real:
        // Si el cliente manda un tax, aquí podriamos recalcularlo.
        venta.setTotal(venta.getSubtotal().add(venta.getTax()));

        return ventaRepository.save(venta);
    }

    public List<VentaDashboardDTO> getVentasAgrupadasPorDia() {
        List<Object[]> resultados = ventaRepository.findTotalVentasAgrupadasPorDia();
        return resultados.stream()
                .map(obj -> new VentaDashboardDTO((String) obj[0], (BigDecimal) obj[1]))
                .collect(Collectors.toList());
    }

    @Transactional
    public void clearVentas() {
        ventaRepository.deleteAll();
    }
}
