package com.empresa.gestionproductos.service.impl;

import com.empresa.gestionproductos.entity.Producto;
import com.empresa.gestionproductos.repository.ProductoRepository;
import com.empresa.gestionproductos.service.ProductoService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Subquery;
import jakarta.persistence.criteria.Root;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductoServiceImpl implements ProductoService {

    private final ProductoRepository productoRepository;

    @Override
    public List<Producto> findAll() {
        return productoRepository.findAll();
    }

    @Override
    public Page<Producto> findWithFilters(String nombre, String categoria, Boolean estado,
                                          Double precioMin, Double precioMax, Pageable pageable) {
        Specification<Producto> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (nombre != null && !nombre.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("nombre")),
                        "%" + nombre.toLowerCase() + "%"));
            }
            if (categoria != null && !categoria.isBlank()) {
                predicates.add(cb.equal(root.get("categoria"), categoria));
            }
            if (estado != null) {
                predicates.add(cb.equal(root.get("estado"), estado));
            }
            if (precioMin != null || precioMax != null) {
                LocalDate hoy = LocalDate.now();
                Subquery<Double> subquery = query.subquery(Double.class);
                Root<?> precioRoot = subquery.from(
                        com.empresa.gestionproductos.entity.Precio.class);
                subquery.select(precioRoot.get("monto").as(Double.class));
                List<Predicate> subPreds = new ArrayList<>();
                subPreds.add(cb.equal(precioRoot.get("producto"), root));
                subPreds.add(cb.lessThanOrEqualTo(
                        precioRoot.get("fechaInicioVigencia"), hoy));
                subPreds.add(cb.or(
                        cb.isNull(precioRoot.get("fechaFinVigencia")),
                        cb.greaterThanOrEqualTo(precioRoot.get("fechaFinVigencia"), hoy)
                ));
                subquery.where(subPreds.toArray(new Predicate[0]));
                if (precioMin != null)
                    predicates.add(cb.greaterThanOrEqualTo(
                            subquery.as(Double.class), cb.literal(precioMin)));
                if (precioMax != null)
                    predicates.add(cb.lessThanOrEqualTo(
                            subquery.as(Double.class), cb.literal(precioMax)));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return productoRepository.findAll(spec, pageable);
    }

    @Override
    public Producto findById(Integer id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Producto no encontrado con id: " + id));
    }

    @Override
    @Transactional
    public Producto save(Producto producto) {
        return productoRepository.save(producto);
    }

    // PUT: reemplaza todos los campos editables
    @Override
    @Transactional
    public Producto update(Integer id, Producto datos) {
        Producto existing = findById(id);
        existing.setNombre(datos.getNombre());
        existing.setDescripcion(datos.getDescripcion());
        existing.setCategoria(datos.getCategoria());
        existing.setEstado(datos.getEstado());
        return productoRepository.save(existing);
    }

    // PATCH: solo cambia el estado activo/inactivo
    @Override
    @Transactional
    public Producto patchEstado(Integer id, Boolean estado) {
        Producto existing = findById(id);
        existing.setEstado(estado);
        return productoRepository.save(existing);
    }

    // PATCH: solo cambia la categoría
    @Override
    @Transactional
    public Producto patchCategoria(Integer id, String categoria) {
        if (categoria == null || categoria.isBlank()) {
            throw new IllegalArgumentException("La categoría no puede estar vacía.");
        }
        Producto existing = findById(id);
        existing.setCategoria(categoria);
        return productoRepository.save(existing);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        findById(id);
        productoRepository.deleteById(id);
    }

    @Override
    public List<String> findCategorias() {
        return productoRepository.findAll()
                .stream()
                .map(Producto::getCategoria)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }
}