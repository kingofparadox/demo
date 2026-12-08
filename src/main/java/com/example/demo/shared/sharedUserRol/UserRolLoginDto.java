package com.example.demo.shared.sharedUserRol;

import jakarta.validation.constraints.NotBlank;

public record UserRolLoginDto(
    @NotBlank (message = "para logearse necesitamos un correo")
    String correo,
    @NotBlank (message = "para logearse necesitamos una contraseña")
    String password
    
) {
    
}
