package com.example.demo.avanzado;

import com.example.demo.model.Producto;
import com.example.demo.model.VentaItem;
import com.example.demo.repository.ProductoRepository;
import com.example.demo.repository.VentaItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
@RequiredArgsConstructor
public class LinearRegressionAI {

    private final VentaItemRepository ventaItemRepository;
    private final ProductoRepository productoRepository;

    @Transactional(readOnly = true)
    public String predictStockExhaustion(Long productoId) {
        Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
        
        if (producto.getStock() <= 0) {
            return "Alerta: El producto " + producto.getName() + " ya está agotado.";
        }

        List<VentaItem> ventas = ventaItemRepository.findByProductId(productoId);
        if (ventas.isEmpty()) {
            return "Alerta: No hay historial de ventas suficiente para predecir el agotamiento del producto " + producto.getName() + ".";
        }

        LocalDateTime firstSaleDate = ventas.stream()
                .map(vi -> vi.getVenta().getDate())
                .min(LocalDateTime::compareTo)
                .orElse(LocalDateTime.now());
        
        Map<Long, Integer> dailySales = new TreeMap<>();
        for (VentaItem vi : ventas) {
            long daysSinceFirstDate = ChronoUnit.DAYS.between(firstSaleDate, vi.getVenta().getDate());
            dailySales.merge(daysSinceFirstDate, vi.getQuantity(), Integer::sum);
        }

        if (dailySales.size() < 2) {
             return "Alerta: No hay historial de ventas en diferentes días para predecir el agotamiento del producto " + producto.getName() + ".";
        }

        long n = dailySales.size();
        double sumX = 0;
        double sumY = 0;
        double sumXY = 0;
        double sumX2 = 0;

        double cumulativeY = 0;

        for (Map.Entry<Long, Integer> entry : dailySales.entrySet()) {
            double x = entry.getKey();
            cumulativeY += entry.getValue();
            double y = cumulativeY;

            sumX += x;
            sumY += y;
            sumXY += x * y;
            sumX2 += x * x;
        }

        double denominator = (n * sumX2 - sumX * sumX);
        if (denominator == 0) {
            return "Alerta: Datos insuficientes o colineales, no se puede calcular predicción para el producto " + producto.getName() + ".";
        }

        double m = (n * sumXY - sumX * sumY) / denominator;

        if (m <= 0) {
            return "Alerta: La tendencia de ventas es inestable para predecir el agotamiento del producto " + producto.getName() + ".";
        }

        double targetY = cumulativeY + producto.getStock();
        double b = (sumY - m * sumX) / n;
        
        double x_target = (targetY - b) / m;
        
        long totalDaysPassedSpan = ChronoUnit.DAYS.between(firstSaleDate, LocalDateTime.now());
        double daysRemaining = Math.max(0, x_target - totalDaysPassedSpan);
        int days = (int) Math.round(daysRemaining);

        if (days == 0) {
             return "Alerta: A este ritmo de ventas, el producto " + producto.getName() + " se agotará hoy o mañana.";
        }

        return "Alerta: A este ritmo de ventas, el producto " + producto.getName() + " se agotará en " + days + " días.";
    }
}
