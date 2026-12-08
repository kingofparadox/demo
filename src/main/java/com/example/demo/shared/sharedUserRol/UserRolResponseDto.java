package com.example.demo.shared.sharedUserRol;

import com.example.demo.model.UserModel;
import com.example.demo.shared.sharedDireccion.DireccionDto;

import jakarta.validation.constraints.NotBlank;

public record UserRolResponseDto(
    Long id,
    @NotBlank(message = "debemos tener Nombre")  String nombres,
    @NotBlank(message = "debemos tener Apellido") String apellidos,
    DireccionDto direccion,
    @NotBlank(message = "debemos tener Correo") String correo,
    @NotBlank(message = "debemos tener Rol") String rol
) {
    public static UserRolResponseDto fromEntity(UserModel user) {
    String nombresCompletos = (user.getNombre() + " " + 
                (user.getSegundoNombre() != null ? user.getSegundoNombre() : "")).trim();
        
        String apellidosCompletos = (user.getApellido() + " " + 
                (user.getSegundoApellido() != null ? user.getSegundoApellido() : "")).trim();

        return new UserRolResponseDto(
                user.getId(),
                nombresCompletos,
                apellidosCompletos,
                user.getDireccion(),
                user.getCorreo(),
                user.getRol().getNombre() 
        );
    }   
}
