package com.example.demo.shared.sharedUserRol;

import com.example.demo.model.RolModel;
import com.example.demo.model.UserModel;
import com.example.demo.shared.sharedDireccion.DireccionDto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UserRolUpdateDto(
    @Email(message = "Formato de correo inválido")
        String correo,

        @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
        String password,

        String nombre,
        String segundoNombre,
        String apellido,
        String segundoApellido,
        String rolNombre,

        @Valid
        DireccionDto direccion
) {
    public void applyToEntity(UserModel entity, RolModel nuevoRol, String nuevaPasswordEncriptada) {
        if (correo != null && !correo.isBlank()) {
            entity.setCorreo(correo.trim().toLowerCase());
        }

        if (nuevaPasswordEncriptada != null) {
            entity.setPassword(nuevaPasswordEncriptada);
        }

        if (nombre != null && !nombre.isBlank()) {
            entity.setNombre(nombre.trim());
        }

        if (segundoNombre != null) {
            entity.setSegundoNombre(segundoNombre.isBlank() ? null : segundoNombre.trim());
        }

        if (apellido != null && !apellido.isBlank()) {
            entity.setApellido(apellido.trim());
        }

        if (segundoApellido != null) {
            entity.setSegundoApellido(segundoApellido.isBlank() ? null : segundoApellido.trim());
        }

        if (nuevoRol != null) {
            entity.setRol(nuevoRol);
        }

        if (direccion != null) {
            entity.setDireccion(direccion);
        }
    }
}
