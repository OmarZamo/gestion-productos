package com.empresa.gestionproductos.repository;

import com.empresa.gestionproductos.entity.Precio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PrecioRepository extends JpaRepository<Precio, Integer> {

    List<Precio> findByProducto_IdProducto(Integer idProducto);

    // Precio vigente: inicio <= hoy AND (fin IS NULL OR fin >= hoy)
    @Query("""
        SELECT p FROM Precio p
        WHERE p.producto.idProducto = :idProducto
          AND p.fechaInicioVigencia <= CURRENT_DATE
          AND (p.fechaFinVigencia IS NULL OR p.fechaFinVigencia >= CURRENT_DATE)
        ORDER BY p.fechaInicioVigencia DESC
        LIMIT 1
    """)
    Optional<Precio> findPrecioVigente(@Param("idProducto") Integer idProducto);

    // Verifica si hay traslape de fechas para un producto (excluyendo el precio que se edita)
    @Query("""
        SELECT COUNT(p) > 0 FROM Precio p
        WHERE p.producto.idProducto = :idProducto
          AND p.idPrecio <> :excludeId
          AND p.fechaInicioVigencia <= :fin
          AND (p.fechaFinVigencia IS NULL OR p.fechaFinVigencia >= :inicio)
    """)
    boolean existeSolapamiento(
        @Param("idProducto") Integer idProducto,
        @Param("inicio") java.time.LocalDate inicio,
        @Param("fin") java.time.LocalDate fin,
        @Param("excludeId") Integer excludeId
    );
}