package com.example.demo.repository;

import com.example.demo.model.VentaItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VentaItemRepository extends JpaRepository<VentaItem, Long> {
    List<VentaItem> findByProductId(Long productId);

    @org.springframework.data.jpa.repository.Query(value = "SELECT v2.product FROM VentaItem v1 JOIN VentaItem v2 ON v1.venta = v2.venta WHERE v1.product.id = :productId AND v2.product.id != :productId GROUP BY v2.product ORDER BY COUNT(v2.product) DESC")
    List<com.example.demo.model.Producto> findMostFrequentCrossSellingProducts(@org.springframework.data.repository.query.Param("productId") Long productId, org.springframework.data.domain.Pageable pageable);
}
