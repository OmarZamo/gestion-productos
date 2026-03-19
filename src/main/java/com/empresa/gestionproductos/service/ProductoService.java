package com.empresa.gestionproductos.service;

import com.empresa.gestionproductos.entity.Producto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface ProductoService {
    List<Producto> findAll();
    Page<Producto> findWithFilters(String nombre, String categoria, Boolean estado,
                                   Double precioMin, Double precioMax, Pageable pageable);
    Producto findById(Integer id);
    Producto save(Producto producto);
    Producto update(Integer id, Producto producto);
    Producto patchEstado(Integer id, Boolean estado);
    Producto patchCategoria(Integer id, String categoria);
    void delete(Integer id);
    List<String> findCategorias();
}