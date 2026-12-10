package com.example.demo.shared.sharedCategoriaProducto;

import java.util.List;

import com.example.demo.model.ProductoModel;
public record ProductoResponseDto(
    Long id,
    String codigoBarras,
    String nombreProducto,
    Integer precio,
    Integer descuento,
    Integer precioFinal,
    Integer stock,
    String categoria,
    List<String> imagenes
) {
    public static ProductoResponseDto fromEntity(ProductoModel entity) {
        int precioBase = entity.getPrecio() != null ? entity.getPrecio() : 0;
        int desc = entity.getDescuento() != null ? entity.getDescuento() : 0;
        int finalCalc = precioBase - ((precioBase * desc) / 100);
        List<String> imgs = entity.getImagenes() != null
                ? List.copyOf(entity.getImagenes())
                : List.of();

        return new ProductoResponseDto(
            entity.getId(),
            entity.getCodigoBarras(),
            entity.getNombreProducto(),
            precioBase,
            desc,
            finalCalc,
            entity.getStock(),
            entity.getCategoria().getNombre(),
            imgs
        );
    }
}