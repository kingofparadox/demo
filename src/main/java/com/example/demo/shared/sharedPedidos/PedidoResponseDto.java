package com.example.demo.shared.sharedPedidos;

import java.time.LocalDateTime;

import com.example.demo.model.PedidosModel;
import com.example.demo.shared.sharedDireccion.DireccionDto;

public record PedidoResponseDto(
    Long id,
    String descripcion,
    boolean entregado,
    LocalDateTime fecha,
    LocalDateTime fechaEntrega,
    Long usuarioId,
    String correoUsuario,
    Long boletaId,
    DireccionDto direccion
) {
    public static PedidoResponseDto fromEntity(PedidosModel entity) {
        return new PedidoResponseDto(
            entity.getId(),
            entity.getDescripcion(),
            entity.isEntregado(),
            entity.getFecha(),
            entity.getFechaEntrega(),
            entity.getUsuario().getId(),
            entity.getUsuario().getCorreo(),
            entity.getBoleta().getId(),
            entity.getDireccion()
        );
    }
}
