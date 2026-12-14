package com.example.demo.shared.sharedCategoriaProducto;

import java.util.ArrayList;
import java.util.List;

import com.example.demo.model.CategoriaModel;
import com.example.demo.model.ProductoModel;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record ProductoRequestDto(
        @NotBlank(message = "El código de barras es obligatorio")
        String codigoBarras,

        @NotBlank(message = "El nombre del producto es obligatorio")
        String nombreProducto,

        @NotNull(message = "El precio es obligatorio")
        @Positive(message = "El precio debe ser mayor a 0")
        Integer precio,

        @NotNull(message = "El stock es obligatorio")
        @PositiveOrZero(message = "El stock no puede ser negativo")
        Integer stock,

        // Monto a rebajar por unidad, en CLP (NO es un porcentaje)
        @Min(value = 0, message = "El descuento no puede ser negativo")
        Integer descuento,

        @NotBlank(message = "La categoría es obligatoria")
        String categoria,

        List<String> imagenes
) {

    /**
     * La rebaja debe ser menor al precio: así el precio final siempre es mayor a 0.
     * Si precio o descuento vienen nulos se omite aquí; ya los validan sus propias anotaciones.
     */
    @JsonIgnore
    @AssertTrue(message = "El descuento debe ser menor al precio")
    public boolean isDescuentoMenorAlPrecio() {
        return descuento == null || precio == null || descuento < precio;
    }

    public ProductoModel toEntity(CategoriaModel categoria) {
        ProductoModel producto = new ProductoModel();
        applyToEntity(producto, categoria);
        return producto;
    }

    public void applyToEntity(ProductoModel producto, CategoriaModel categoria) {
        producto.setCodigoBarras(codigoBarras.trim());
        producto.setNombreProducto(nombreProducto.trim());
        producto.setPrecio(precio);
        producto.setStock(stock);
        producto.setDescuento(descuento != null ? descuento : 0);
        if (categoria != null) {
            producto.setCategoria(categoria);
        }

        List<String> imagenesLimpias = new ArrayList<>();
        if (imagenes != null) {
            for (String img : imagenes) {
                if (img != null && !img.isBlank()) {
                    imagenesLimpias.add(img.trim());
                }
            }
        }
        producto.setImagenes(imagenesLimpias);
    }
}