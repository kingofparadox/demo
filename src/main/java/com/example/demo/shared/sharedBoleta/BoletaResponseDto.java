package com.example.demo.shared.sharedBoleta;

import java.time.LocalDateTime;
import java.util.List;

import com.example.demo.model.BoletasDetallesModel;
import com.example.demo.model.BoletasModel;

public record BoletaResponseDto
(
    Long id,
    String correoUsuario,
    LocalDateTime fechaEmision,
    String estado,
    Integer subtotal,
    Integer descuentoTotal,
    Integer total,
    List<DetalleResponseDto> detalles
) {
    public record DetalleResponseDto(
        Long id,
        Long productoId,
        String nombreProducto,
        Integer precioUnitario,
        Integer cantidad,
        Integer descuento,
        Integer subtotal){
        
        public static DetalleResponseDto fromEntity(BoletasDetallesModel detalle) {
            return new DetalleResponseDto(
                    detalle.getId(),
                    detalle.getProducto().getId(),
                    detalle.getNombreProducto(),
                    detalle.getPrecioUnitario(),
                    detalle.getCantidad(),
                    detalle.getDescuento(),
                    detalle.getSubtotal()
            );
        }
        }
    public static BoletaResponseDto fromEntity(BoletasModel boleta) {
        List<DetalleResponseDto> itemsDto = boleta.getDetalles().stream()
                .map(DetalleResponseDto::fromEntity)
                .toList();

        return new BoletaResponseDto(
                boleta.getId(),
                boleta.getUser().getCorreo(),
                boleta.getFechaEmision(),
                boleta.getEstado(),
                boleta.getSubtotal(),
                boleta.getDescuentoTotal(),
                boleta.getTotal(),
                itemsDto
        );
    }

} 