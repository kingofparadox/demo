package com.example.demo.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.repo.DetalleBoletaRepo;
import com.example.demo.service.BoletasService;
import com.example.demo.shared.sharedBoleta.BoletaResponseDto;
import com.example.demo.shared.sharedCategoriaProducto.ProdctoPedido;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/boletas")
@RequiredArgsConstructor
@Tag(name = "Boletas", description = "Emisión de boletas, confirmación de pagos, anulación, historial y reportes de ventas")
public class BoletasController {

    private final BoletasService boletasService;

    @Operation(
        summary = "Crear boleta",
        description = "Genera una boleta a partir del correo del usuario y la lista de productos solicitados, descontando stock y calculando subtotal, descuento y total"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Boleta emitida correctamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos o cantidad no válida", content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "404", description = "Usuario o producto no encontrado", content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "409", description = "Stock insuficiente para completar la boleta", content = @Content(schema = @Schema(hidden = true)))
    })
    @PostMapping
    public ResponseEntity<BoletaResponseDto> crearBoleta(
            @RequestParam String correo,
            @Valid @RequestBody List<ProdctoPedido> pedido
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(boletasService.create(pedido, correo));
    }

    @Operation(
        summary = "Confirmar pago de boleta",
        description = "Valida que el monto pagado coincida con el total de la boleta y marca su estado como PAGADA"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Pago confirmado o boleta ya pagada"),
        @ApiResponse(responseCode = "400", description = "El monto pagado no coincide con el total de la boleta", content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "404", description = "Boleta no encontrada", content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "409", description = "No se puede pagar una boleta anulada", content = @Content(schema = @Schema(hidden = true)))
    })
    @PatchMapping("/{boletaId}/confirmar-pago")
    public ResponseEntity<BoletaResponseDto> confirmarPago(
            @PathVariable Long boletaId,
            @RequestParam(required = true) Integer montoPagado
    ) {
        return ResponseEntity.ok(boletasService.confirmarPago(boletaId, montoPagado));
    }

    @Operation(
        summary = "Anular boleta",
        description = "Cambia el estado de una boleta EMITIDA a ANULADA"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Boleta anulada o ya anulada"),
        @ApiResponse(responseCode = "404", description = "Boleta no encontrada", content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "409", description = "Estado inválido para anular (por ejemplo, boleta PAGADA)", content = @Content(schema = @Schema(hidden = true)))
    })
    @PatchMapping("/{boletaId}/anular")
    public ResponseEntity<BoletaResponseDto> anularBoleta(@PathVariable Long boletaId) {
        return ResponseEntity.ok(boletasService.anularBoleta(boletaId));
    }

    @Operation(
        summary = "Listar boletas por usuario",
        description = "Devuelve el historial de boletas asociadas al correo del usuario"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Boletas del usuario obtenidas"),
        @ApiResponse(responseCode = "404", description = "Usuario no encontrado o sin boletas registradas", content = @Content(schema = @Schema(hidden = true)))
    })
    @GetMapping("/usuario")
    public ResponseEntity<List<BoletaResponseDto>> boletasPorUsuario(@RequestParam String correo) {
        return ResponseEntity.ok(boletasService.boletasUser(correo));
    }

    @Operation(
        summary = "Eliminar boleta",
        description = "Elimina una boleta únicamente si se encuentra en estado ANULADA o EMITIDA"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Boleta eliminada correctamente"),
        @ApiResponse(responseCode = "404", description = "Boleta no encontrada", content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "409", description = "No se permite eliminar boletas en su estado actual", content = @Content(schema = @Schema(hidden = true)))
    })
    @DeleteMapping("/{boletaId}")
    public ResponseEntity<Void> eliminarBoleta(@PathVariable Long boletaId) {
        boletasService.eliminarBoleta(boletaId);
        return ResponseEntity.noContent().build();
    }

    @Operation(
        summary = "Reporte de boletas pagadas por total descendente",
        description = "Lista las boletas en estado PAGADA dentro del rango de fecha y hora indicado, ordenadas de mayor a menor total"
    )
    @ApiResponse(responseCode = "200", description = "Reporte de boletas pagadas obtenido")
    @GetMapping("/reportes/pagadas-por-total")
    public ResponseEntity<List<BoletaResponseDto>> boletasPagadasPorTotalDescEnRango(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin
    ) {
        return ResponseEntity.ok(boletasService.boletasPagadasPorTotalDescEnRango(inicio, fin));
    }

    @Operation(
        summary = "Top productos más vendidos",
        description = "Devuelve el ranking de productos más vendidos según el límite indicado (por defecto 5)"
    )
    @ApiResponse(responseCode = "200", description = "Ranking de productos obtenido")
    @GetMapping("/reportes/top-productos")
    public ResponseEntity<List<DetalleBoletaRepo.ProductoVendidoResumen>> topProductosMasVendidos(
            @RequestParam(defaultValue = "5") int limite
    ) {
        return ResponseEntity.ok(boletasService.topProductosMasVendidos(limite));
    }

    @Operation(
        summary = "Top productos más vendidos por rango de fechas",
        description = "Devuelve el ranking de productos más vendidos entre las fechas 'desde' y 'hasta' (YYYY-MM-DD)"
    )
    @ApiResponse(responseCode = "200", description = "Ranking por rango de fechas obtenido")
    @GetMapping("/reportes/top-productos/rango")
    public ResponseEntity<List<DetalleBoletaRepo.ProductoVendidoResumen>> topProductosEnRango(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(defaultValue = "5") int limite
    ) {
        return ResponseEntity.ok(boletasService.topProductosEnRango(desde, hasta, limite));
    }
}