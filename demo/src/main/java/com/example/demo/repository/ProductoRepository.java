package com.example.demo.repository;

import com.example.demo.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    // Encuentra el ID más bajo disponible (reutiliza huecos)
    // Si la tabla está vacía o el 1 no existe, debes manejarlo en el service, o bien esta query ayuda:
    @Query(value = "SELECT MIN(t1.id + 1) AS next_id " +
                   "FROM (SELECT 0 AS id UNION ALL SELECT id FROM producto) t1 " +
                   "LEFT JOIN producto t2 ON t1.id + 1 = t2.id " +
                   "WHERE t2.id IS NULL", nativeQuery = true)
    Long findFirstAvailableId();

    boolean existsByCodigo(String codigo);

    Optional<Producto> findByCodigo(String codigo);

    // Para el buscador optimizado en el servidor
    List<Producto> findByNameContainingIgnoreCaseOrCodigoContainingIgnoreCase(String name, String codigo);
}
