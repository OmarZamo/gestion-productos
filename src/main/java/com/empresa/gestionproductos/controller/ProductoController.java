package com.empresa.gestionproductos.controller;

import com.empresa.gestionproductos.entity.Precio;
import com.empresa.gestionproductos.entity.Producto;
import com.empresa.gestionproductos.service.PrecioService;
import com.empresa.gestionproductos.service.ProductoService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/productos")
@RequiredArgsConstructor
public class ProductoController {

    private final ProductoService productoService;
    private final PrecioService precioService;

    // ─────────────────────────────────────────────────────────────
    // GET  /productos  — Listado con filtros y paginación
    // ─────────────────────────────────────────────────────────────
    @GetMapping
    public String listar(
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) Boolean estado,
            @RequestParam(required = false) Double precioMin,
            @RequestParam(required = false) Double precioMax,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        Page<Producto> pageResult = productoService.findWithFilters(
                nombre, categoria, estado, precioMin, precioMax,
                PageRequest.of(page, 10, Sort.by("fechaCreacion").descending()));

        model.addAttribute("productos", pageResult.getContent());
        model.addAttribute("preciosVigentes", pageResult.getContent().stream()
                .collect(Collectors.toMap(
                        Producto::getIdProducto,
                        p -> precioService.findPrecioVigente(p.getIdProducto())
                                .map(pr -> "$" + pr.getMonto())
                                .orElse("Sin precio"))));
        model.addAttribute("categorias", productoService.findCategorias());
        model.addAttribute("totalPages", pageResult.getTotalPages());
        model.addAttribute("currentPage", page);
        model.addAttribute("nombre", nombre);
        model.addAttribute("categoria", categoria);
        model.addAttribute("estado", estado);
        model.addAttribute("precioMin", precioMin);
        model.addAttribute("precioMax", precioMax);
        return "productos/lista";
    }

    // ─────────────────────────────────────────────────────────────
    // GET  /productos/nuevo  — Formulario crear
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("producto", new Producto());
        model.addAttribute("categorias", productoService.findCategorias());
        return "productos/formulario";
    }

    // ─────────────────────────────────────────────────────────────
    // GET  /productos/editar/{id}  — Formulario editar (PUT completo)
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model) {
        model.addAttribute("producto", productoService.findById(id));
        model.addAttribute("categorias", productoService.findCategorias());
        return "productos/formulario";
    }

    // ─────────────────────────────────────────────────────────────
    // POST /productos/guardar  — Crear o actualizar completo (PUT)
    // ─────────────────────────────────────────────────────────────
    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute Producto producto,
                          BindingResult result,
                          Model model,
                          RedirectAttributes flash) {
        if (result.hasErrors()) {
            model.addAttribute("categorias", productoService.findCategorias());
            return "productos/formulario";
        }
        if (producto.getIdProducto() == null) {
            productoService.save(producto);
            flash.addFlashAttribute("exito", "Producto creado correctamente.");
        } else {
            productoService.update(producto.getIdProducto(), producto);
            flash.addFlashAttribute("exito", "Producto actualizado correctamente.");
        }
        return "redirect:/productos";
    }

    // ─────────────────────────────────────────────────────────────
    // POST /productos/eliminar/{id}  — Eliminar
    // (POST porque HTML forms no soportan DELETE nativo)
    // ─────────────────────────────────────────────────────────────
    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id, RedirectAttributes flash) {
        productoService.delete(id);
        flash.addFlashAttribute("exito", "Producto eliminado correctamente.");
        return "redirect:/productos";
    }

    // ─────────────────────────────────────────────────────────────
    // PATCH /productos/{id}/estado  — Cambio parcial: solo estado
    // Llamado desde JS con fetch() en la vista, responde JSON
    // ─────────────────────────────────────────────────────────────
    @PatchMapping("/{id}/estado")
    @ResponseBody
    public ResponseEntity<?> patchEstado(@PathVariable Integer id,
                                         @RequestParam Boolean estado) {
        try {
            Producto actualizado = productoService.patchEstado(id, estado);
            return ResponseEntity.ok(Map.of(
                    "id",      actualizado.getIdProducto(),
                    "estado",  actualizado.getEstado(),
                    "mensaje", "Estado actualizado correctamente"
            ));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────────────────────
    // PATCH /productos/{id}/categoria  — Cambio parcial: solo categoría
    // ─────────────────────────────────────────────────────────────
    @PatchMapping("/{id}/categoria")
    @ResponseBody
    public ResponseEntity<?> patchCategoria(@PathVariable Integer id,
                                            @RequestParam String categoria) {
        try {
            Producto actualizado = productoService.patchCategoria(id, categoria);
            return ResponseEntity.ok(Map.of(
                    "id",        actualizado.getIdProducto(),
                    "categoria", actualizado.getCategoria(),
                    "mensaje",   "Categoría actualizada correctamente"
            ));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────────────────────
    // GET  /productos/{id}/precios  — Vista de precios del producto
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/{id}/precios")
    public String precios(@PathVariable Integer id, Model model) {
        Producto producto = productoService.findById(id);
        model.addAttribute("producto", producto);
        model.addAttribute("precios", precioService.findByProducto(id));
        model.addAttribute("precioVigente", precioService.findPrecioVigente(id).orElse(null));
        model.addAttribute("nuevoPrecio", new Precio());
        return "productos/precios";
    }

    // ─────────────────────────────────────────────────────────────
    // POST /productos/{id}/precios/agregar  — Agregar precio completo
    // ─────────────────────────────────────────────────────────────
    @PostMapping("/{id}/precios/agregar")
    public String agregarPrecio(@PathVariable Integer id,
                                @Valid @ModelAttribute("nuevoPrecio") Precio precio,
                                BindingResult result,
                                Model model,
                                RedirectAttributes flash) {
        if (result.hasErrors()) {
            model.addAttribute("producto", productoService.findById(id));
            model.addAttribute("precios", precioService.findByProducto(id));
            model.addAttribute("precioVigente", precioService.findPrecioVigente(id).orElse(null));
            return "productos/precios";
        }
        try {
            precioService.save(id, precio);
            flash.addFlashAttribute("exito", "Precio agregado correctamente.");
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/productos/" + id + "/precios";
    }

    // ─────────────────────────────────────────────────────────────
    // PATCH /productos/{idProducto}/precios/{idPrecio}/monto
    // Cambio parcial: solo el monto de un precio existente
    // Llamado desde JS con fetch(), responde JSON
    // ─────────────────────────────────────────────────────────────
    @PatchMapping("/{idProducto}/precios/{idPrecio}/monto")
    @ResponseBody
    public ResponseEntity<?> patchMontoPrecio(@PathVariable Integer idProducto,
                                              @PathVariable Integer idPrecio,
                                              @RequestParam BigDecimal monto) {
        try {
            Precio actualizado = precioService.patchMonto(idPrecio, monto);
            return ResponseEntity.ok(Map.of(
                    "idPrecio", actualizado.getIdPrecio(),
                    "monto",    actualizado.getMonto(),
                    "mensaje",  "Monto actualizado correctamente"
            ));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────────────────────
    // POST /productos/{idProducto}/precios/eliminar/{idPrecio}
    // ─────────────────────────────────────────────────────────────
    @PostMapping("/{idProducto}/precios/eliminar/{idPrecio}")
    public String eliminarPrecio(@PathVariable Integer idProducto,
                                 @PathVariable Integer idPrecio,
                                 RedirectAttributes flash) {
        precioService.delete(idPrecio);
        flash.addFlashAttribute("exito", "Precio eliminado.");
        return "redirect:/productos/" + idProducto + "/precios";
    }
}