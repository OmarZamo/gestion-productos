package com.empresa.gestionproductos.service;

import com.empresa.gestionproductos.entity.Precio;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface PrecioService {
    List<Precio> findByProducto(Integer idProducto);
    Optional<Precio> findPrecioVigente(Integer idProducto);
    Precio save(Integer idProducto, Precio precio);
    Precio patchMonto(Integer idPrecio, BigDecimal monto);
    void delete(Integer idPrecio);
}