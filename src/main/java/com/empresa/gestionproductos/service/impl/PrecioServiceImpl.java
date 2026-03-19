package com.empresa.gestionproductos.service.impl;

import com.empresa.gestionproductos.entity.Precio;
import com.empresa.gestionproductos.entity.Producto;
import com.empresa.gestionproductos.repository.PrecioRepository;
import com.empresa.gestionproductos.service.PrecioService;
import com.empresa.gestionproductos.service.ProductoService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PrecioServiceImpl implements PrecioService {

    private final PrecioRepository precioRepository;
    private final ProductoService productoService;

    @Override
    public List<Precio> findByProducto(Integer idProducto) {
        return precioRepository.findByProducto_IdProducto(idProducto);
    }

    @Override
    public Optional<Precio> findPrecioVigente(Integer idProducto) {
        return precioRepository.findPrecioVigente(idProducto);
    }

    // POST/PUT: guarda un precio nuevo validando solapamiento
    @Override
    @Transactional
    public Precio save(Integer idProducto, Precio precio) {
        Producto producto = productoService.findById(idProducto);

        // 1. Validar que fecha fin no sea anterior a fecha inicio
        if (precio.getFechaFinVigencia() != null &&
            precio.getFechaFinVigencia().isBefore(precio.getFechaInicioVigencia())) {
            throw new IllegalArgumentException(
                "La fecha de fin de vigencia no puede ser anterior a la fecha de inicio.");
        }

        // 2. Buscar si hay un precio vigente activo (fin = NULL)
        //    y cerrarlo automáticamente el día anterior al inicio del nuevo
        precioRepository.findPrecioVigente(idProducto).ifPresent(vigente -> {
            LocalDate nuevaFechaFin = precio.getFechaInicioVigencia().minusDays(1);

            // Solo cerrar si el nuevo precio inicia DESPUÉS del vigente
            if (nuevaFechaFin.isBefore(vigente.getFechaInicioVigencia())) {
                throw new IllegalArgumentException(
                    "La fecha de inicio (" + precio.getFechaInicioVigencia() +
                    ") debe ser posterior al inicio del precio vigente (" +
                    vigente.getFechaInicioVigencia() + ").");
            }

            vigente.setFechaFinVigencia(nuevaFechaFin);
            precioRepository.save(vigente);
        });

        // 3. Validar solapamiento con precios que SÍ tienen fecha fin explícita
        int excludeId = precio.getIdPrecio() != null ? precio.getIdPrecio() : -1;
        LocalDate fechaFin = precio.getFechaFinVigencia() != null
                ? precio.getFechaFinVigencia()
                : LocalDate.of(9999, 12, 31);

        boolean solapa = precioRepository.existeSolapamiento(
                idProducto, precio.getFechaInicioVigencia(), fechaFin, excludeId);

        if (solapa) {
            throw new IllegalArgumentException(
                "Ya existe un precio en ese rango de fechas para este producto.");
        }

        // 4. Guardar el nuevo precio
        precio.setProducto(producto);
        return precioRepository.save(precio);
    }

    // PATCH: solo actualiza el monto de un precio existente
    @Override
    @Transactional
    public Precio patchMonto(Integer idPrecio, BigDecimal monto) {
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor a 0.");
        }
        Precio existing = precioRepository.findById(idPrecio)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Precio no encontrado con id: " + idPrecio));
        existing.setMonto(monto);
        return precioRepository.save(existing);
    }

    @Override
    @Transactional
    public void delete(Integer idPrecio) {
        if (!precioRepository.existsById(idPrecio)) {
            throw new EntityNotFoundException("Precio no encontrado con id: " + idPrecio);
        }
        precioRepository.deleteById(idPrecio);
    }
}