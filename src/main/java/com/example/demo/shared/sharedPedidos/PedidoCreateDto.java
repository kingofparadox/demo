package com.example.demo.shared.sharedPedidos;

import com.example.demo.model.BoletasModel;
import com.example.demo.model.PedidosModel;
import com.example.demo.model.UserModel;
import com.example.demo.shared.sharedDireccion.DireccionDto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PedidoCreateDto(
    @NotBlank(message = "La descripción es obligatoria")
        String descripcion,

        @NotBlank(message = "El correo del usuario es obligatorio")
        @Email(message = "Formato de correo inválido")
        String correoUsuario,

        @NotNull (message = "El ID de la boleta es obligatorio")
        Long boletaId,

        @Valid
        DireccionDto direccion
) {
    public PedidosModel toEntity(UserModel usuario, BoletasModel boleta, DireccionDto direccionFinal) {
        return PedidosModel.builder()
            .descripcion(descripcion.trim())
            .entregado(false)
            .fechaEntrega(null)
            .usuario(usuario)
            .direccion(direccionFinal)
            .boleta(boleta)
            .build();
    }
}
