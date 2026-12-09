package com.example.demo.shared.sharedPedidos;


import java.time.LocalDateTime;

import com.example.demo.model.PedidosModel;

import jakarta.validation.constraints.NotNull;

public record PedidoEntregaDto(
    @NotNull (message = "El estado de entrega es obligatorio")
    Boolean entregado,

    String descripcion
) {
    public void applyToEntity(PedidosModel entity) {
        if (Boolean.TRUE.equals(entregado)) {
            entity.setEntregado(true);
            if (entity.getFechaEntrega() == null) {
                entity.setFechaEntrega(LocalDateTime.now());
            }
        } else {
            entity.setEntregado(false);
            entity.setFechaEntrega(null);
        }

        if (descripcion != null && !descripcion.isBlank()) {
            entity.setDescripcion(descripcion.trim());
        }

    }

}
