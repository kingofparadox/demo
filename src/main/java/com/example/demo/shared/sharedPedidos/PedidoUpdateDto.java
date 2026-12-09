package com.example.demo.shared.sharedPedidos;

import com.example.demo.model.BoletasModel;
import com.example.demo.model.PedidosModel;
import com.example.demo.model.UserModel;
import com.example.demo.shared.sharedDireccion.DireccionDto;

import jakarta.validation.Valid;

public record PedidoUpdateDto(

    String descripcion,
    @Valid
    DireccionDto direccion,
    String correoUsuario,
    Long boletaId
) {
    public void applyToEntity(PedidosModel entity, UserModel nuevoUsuario, BoletasModel nuevaBoleta) {
        if (descripcion != null && !descripcion.isBlank()) {
            entity.setDescripcion(descripcion.trim());
        }

        if (direccion != null) {
            entity.setDireccion(direccion);
        }

        if (nuevoUsuario != null) {
            entity.setUsuario(nuevoUsuario);
        }

        if (nuevaBoleta != null) {
            entity.setBoleta(nuevaBoleta);
        }
    }
}
