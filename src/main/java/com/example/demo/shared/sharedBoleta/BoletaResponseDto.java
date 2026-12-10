package com.example.demo.shared.sharedBoleta;

import java.time.LocalDateTime;
import java.util.List;

import com.example.demo.model.BoletasModel;
import com.example.demo.model.UserModel;

public record BoletaResponseDto(
    Long id,
    String correoUsuario,
    LocalDateTime fechaEmision,
    String estado,
    Integer subtotal,
    Integer descuentoTotal,
    Integer total,
    List<BoletaDetalleDto> detalles
) {
    public static BoletasModel toEntity(Integer subtotal, UserModel user) {
        return BoletasModel.builder()
            .user(user)
            .subtotal(subtotal != null ? subtotal : 0)
            .build();
    }

    public static BoletaResponseDto fromEntity(BoletasModel entity) {
        List<BoletaDetalleDto> detallesDto = entity.getDetalles() != null
            ? entity.getDetalles().stream().map(BoletaDetalleDto::fromEntity).toList()
            : List.of();

        return new BoletaResponseDto(
            entity.getId(),
            entity.getUser().getCorreo(),
            entity.getFechaEmision(),
            entity.getEstado(),
            entity.getSubtotal(),
            entity.getDescuentoTotal(),
            entity.getTotal(),
            detallesDto
        );
    }
}