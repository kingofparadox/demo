package com.example.demo.shared.sharedUserRol;


import com.example.demo.model.RolModel;
import com.example.demo.model.UserModel;
import com.example.demo.shared.sharedDireccion.DireccionDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UserRolCreateDto(
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "Formato de correo inválido")
        String correo,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
        String password,

        @NotBlank(message = "El nombre es obligatorio")
        String nombre,

        String segundoNombre,

        @NotBlank(message = "El apellido es obligatorio")
        String apellido,

        String segundoApellido,

        @NotNull(message = "El rol es obligatorio")
        String rol,

        @Valid
        @NotNull(message = "La dirección es obligatoria")
        DireccionDto direccion
) {
    public UserModel toEntity(RolModel rol, String passwordEncriptada) {
        return UserModel.builder()
            .correo(correo.trim().toLowerCase())
            .password(passwordEncriptada)
            .nombre(nombre.trim())
            .segundoNombre(segundoNombre != null && !segundoNombre.isBlank() ? segundoNombre.trim() : null)
            .apellido(apellido.trim())
            .segundoApellido(segundoApellido != null && !segundoApellido.isBlank() ? segundoApellido.trim() : null)
            .rol(rol)
            .direccion(direccion)
            .build();
    }
}