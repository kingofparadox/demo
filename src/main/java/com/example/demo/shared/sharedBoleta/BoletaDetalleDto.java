package com.example.demo.shared.sharedBoleta;

import com.example.demo.model.BoletasDetallesModel;
import com.example.demo.model.ProductoModel;

public record BoletaDetalleDto(
        Long id,
        Long productoId,
        String nombreProducto,
        Integer precioUnitario,
        Integer cantidad,
        Integer descuento,
        Integer subtotal
) {
    public static BoletasDetallesModel toEntity(ProductoModel producto, Integer cantidad) {
    int cant = cantidad != null ? cantidad : 0;
    int precioUnit = producto.getPrecio() != null ? producto.getPrecio() : 0;
    int descBase = producto.getDescuento() != null ? producto.getDescuento() : 0;
    int descTotalLinea = descBase * cant;
    int subtotalLinea = precioUnit * cant;

    return BoletasDetallesModel.builder()
            .producto(producto)
            .nombreProducto(producto.getNombreProducto())
            .precioUnitario(precioUnit)
            .cantidad(cant)
            .descuento(descTotalLinea)
            .subtotal(subtotalLinea)
            .build();
    }

    public static BoletaDetalleDto fromEntity(BoletasDetallesModel entity) {
        return new BoletaDetalleDto(
                entity.getId(),
                entity.getProducto().getId(),
                entity.getNombreProducto(),
                entity.getPrecioUnitario(),
                entity.getCantidad(),
                entity.getDescuento(),
                entity.getSubtotal()
        );
    }
}

