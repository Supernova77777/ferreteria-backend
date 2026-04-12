package com.example.demo.repository;

import com.example.demo.model.Venta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface VentaRepository extends JpaRepository<Venta, String> {

    @Query(value = "SELECT DATE(v.date) AS dia, SUM(v.total) AS total " +
                   "FROM venta v " +
                   "GROUP BY DATE(v.date) ORDER BY DATE(v.date)", nativeQuery = true)
    List<Object[]> findTotalVentasAgrupadasPorDia();
}
