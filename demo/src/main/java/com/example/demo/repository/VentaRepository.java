package com.example.demo.repository;

import com.example.demo.model.Venta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface VentaRepository extends JpaRepository<Venta, String> {

    @Query(value = "SELECT DAYNAME(v.date) AS dia, SUM(v.total) AS total " +
                   "FROM venta v " +
                   "GROUP BY DAYNAME(v.date)", nativeQuery = true)
    List<Object[]> findTotalVentasAgrupadasPorDia();
}
