package com.example.demo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.service.ProductosService;
import com.example.demo.shared.sharedCategoriaProducto.CategoriaResponseDto;
import com.example.demo.shared.sharedCategoriaProducto.ProductoRequestDto;
import com.example.demo.shared.sharedCategoriaProducto.ProductoResponseDto;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
@Tag(name = "Productos y Categorías", description = "Gestión de categorías, catálogo de productos y control de stock")
public class ProductosController {

    private final ProductosService productosService;

    // --- Categorías ---

    @Operation(
        summary = "Crear categoría",
        description = "Registra una nueva categoría para agrupar productos"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Categoría creada correctamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos en la categoría", content = @Content(schema = @Schema(hidden = true)))
    })
    @PostMapping("/categorias")
    public ResponseEntity<CategoriaResponseDto> crearCategoria(@Valid @RequestBody CategoriaResponseDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productosService.crear(dto));
    }

    @Operation(
        summary = "Listar categorías",
        description = "Devuelve todas las categorías registradas"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado de categorías obtenido"),
        @ApiResponse(responseCode = "404", description = "No existen categorías registradas", content = @Content(schema = @Schema(hidden = true)))
    })
    @GetMapping("/categorias")
    public ResponseEntity<List<CategoriaResponseDto>> listarCategorias() {
        return ResponseEntity.ok(productosService.listaCategoria());
    }

    @Operation(
        summary = "Actualizar categoría",
        description = "Actualiza una categoría existente identificada por su nombre"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Categoría actualizada"),
        @ApiResponse(responseCode = "404", description = "Categoría no encontrada", content = @Content(schema = @Schema(hidden = true)))
    })
    @PutMapping("/categorias/{nombre}")
    public ResponseEntity<CategoriaResponseDto> actualizarCategoria(
            @PathVariable String nombre,
            @Valid @RequestBody CategoriaResponseDto dto
    ) {
        return ResponseEntity.ok(productosService.update(nombre, dto));
    }

    @Operation(
        summary = "Eliminar categoría",
        description = "Elimina una categoría existente según su nombre"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Categoría eliminada"),
        @ApiResponse(responseCode = "404", description = "Categoría no encontrada", content = @Content(schema = @Schema(hidden = true)))
    })
    @DeleteMapping("/categorias/{nombre}")
    public ResponseEntity<Void> eliminarCategoria(@PathVariable String nombre) {
        productosService.eliminarCategoria(nombre);
        return ResponseEntity.noContent().build();
    }

    // --- Productos ---

    @Operation(
        summary = "Crear producto",
        description = "Registra un nuevo producto asociado a una categoría existente"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Producto creado correctamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos en el producto", content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "404", description = "Categoría no encontrada", content = @Content(schema = @Schema(hidden = true)))
    })
    @PostMapping
    public ResponseEntity<ProductoResponseDto> crearProducto(@Valid @RequestBody ProductoRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productosService.crearProducto(dto));
    }

    @Operation(
        summary = "Listar productos",
        description = "Devuelve todos los productos del catálogo"
    )
    @ApiResponse(responseCode = "200", description = "Listado de productos obtenido")
    @GetMapping
    public ResponseEntity<List<ProductoResponseDto>> listarProductos() {
        return ResponseEntity.ok(productosService.listarProductos());
    }

    @Operation(
        summary = "Listar productos por categoría",
        description = "Filtra los productos pertenecientes al nombre de categoría indicado"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Productos filtrados correctamente"),
        @ApiResponse(responseCode = "404", description = "Categoría no encontrada", content = @Content(schema = @Schema(hidden = true)))
    })
    @GetMapping("/categoria/{nombreCategoria}")
    public ResponseEntity<List<ProductoResponseDto>> listarProductosPorCategoria(
            @PathVariable String nombreCategoria
    ) {
        return ResponseEntity.ok(productosService.listarProductosPorCategoria(nombreCategoria));
    }

    @Operation(
        summary = "Actualizar producto",
        description = "Modifica un producto existente por ID y opcionalmente cambia su categoría"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Producto actualizado"),
        @ApiResponse(responseCode = "404", description = "Producto o categoría no encontrada", content = @Content(schema = @Schema(hidden = true)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<ProductoResponseDto> actualizarProducto(
            @PathVariable Long id,
            @Valid @RequestBody ProductoRequestDto dto
    ) {
        return ResponseEntity.ok(productosService.actualizarProducto(id, dto));
    }

    @Operation(
        summary = "Eliminar producto",
        description = "Elimina un producto existente por su ID"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Producto eliminado"),
        @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content(schema = @Schema(hidden = true)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarProducto(@PathVariable Long id) {
        productosService.eliminarProducto(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
        summary = "Descontar stock por código de barras",
        description = "Valida cantidad positiva y stock disponible antes de descontar unidades del producto"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Stock actualizado correctamente"),
        @ApiResponse(responseCode = "400", description = "Cantidad inválida", content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "404", description = "Producto no encontrado por código de barras", content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "409", description = "Stock insuficiente", content = @Content(schema = @Schema(hidden = true)))
    })
    @PatchMapping("/stock")
    public ResponseEntity<ProductoResponseDto> actualizarStock(
            @RequestParam Integer cantidad,
            @RequestParam String codigoBarras
    ) {
        return ResponseEntity.ok(productosService.actualizarStock(cantidad, codigoBarras));
    }
}