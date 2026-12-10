package com.example.demo.shared.sharedCategoriaProducto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record ProdctoPedido(
    @Min(value = 1, message =  "minimo un producto")
    Integer cantidad,
    @NotBlank(message = "debe tener el codigo de barras")
    String codigoBarras
) {
    
}
