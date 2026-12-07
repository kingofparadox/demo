package com.example.demo.shared.sharedDireccion;

import jakarta.validation.constraints.NotBlank;

public record DireccionDto(
    @NotBlank    String comuna,
    @NotBlank   String calle,
    @NotBlank   String numero,
    boolean casa,
    String nunmeroDep

) {
    public DireccionDto {
        if (casa || nunmeroDep == null || nunmeroDep.isBlank()) {
            nunmeroDep = null;
        } else {
            nunmeroDep = nunmeroDep.trim();
        }
    }
}
