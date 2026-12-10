package com.example.demo.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.service.PedidosService;
import com.example.demo.shared.sharedPedidos.PedidoCreateDto;
import com.example.demo.shared.sharedPedidos.PedidoEntregaDto;
import com.example.demo.shared.sharedPedidos.PedidoResponseDto;
import com.example.demo.shared.sharedPedidos.PedidoUpdateDto;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
@Tag(name = "Pedidos", description = "Gestión de pedidos, direcciones de despacho y control de entregas")
public class PedidosController {

    private final PedidosService pedidosService;

    @Operation(
        summary = "Crear pedido",
        description = "Crea un pedido asociado a un usuario y una boleta existente junto con su dirección de entrega"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Pedido creado correctamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos en el pedido o dirección", content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "404", description = "Usuario o boleta no encontrados", content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "409", description = "Ya existe un pedido asociado a esa boleta", content = @Content(schema = @Schema(hidden = true)))
    })
    @PostMapping
    public ResponseEntity<PedidoResponseDto> crearPedido(@Valid @RequestBody PedidoCreateDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pedidosService.crearPedido(dto));
    }

    @Operation(
        summary = "Obtener pedido por ID",
        description = "Devuelve el detalle de un pedido según su identificador"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Pedido encontrado"),
        @ApiResponse(responseCode = "404", description = "Pedido no encontrado", content = @Content(schema = @Schema(hidden = true)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<PedidoResponseDto> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(pedidosService.obtenerPorId(id));
    }

    @Operation(
        summary = "Obtener pedido por ID de boleta",
        description = "Busca el pedido vinculado a una boleta específica"
    )
    @ApiResponse(responseCode = "200", description = "Consulta realizada correctamente")
    @GetMapping("/boleta/{boletaId}")
    public ResponseEntity<PedidoResponseDto> obtenerPorBoletaId(@PathVariable Long boletaId) {
        return ResponseEntity.ok(pedidosService.obtenerPorBoletaId(boletaId));
    }

    @Operation(
        summary = "Listar pedidos por usuario",
        description = "Lista los pedidos de un usuario por correo y filtra opcionalmente por estado de entrega"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado de pedidos obtenido"),
        @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content(schema = @Schema(hidden = true)))
    })
    @GetMapping("/usuario")
    public ResponseEntity<List<PedidoResponseDto>> listarPorUsuario(
            @RequestParam String correo,
            @RequestParam(required = false) Boolean entregado
    ) {
        if (entregado != null) {
            return ResponseEntity.ok(pedidosService.listarPorUsuarioYEntrega(correo, entregado));
        }
        return ResponseEntity.ok(pedidosService.listarPorUsuario(correo));
    }

    @Operation(
        summary = "Listar pedidos por estado de entrega",
        description = "Devuelve los pedidos entregados (true) o pendientes de entrega (false)"
    )
    @ApiResponse(responseCode = "200", description = "Listado filtrado obtenido")
    @GetMapping("/estado")
    public ResponseEntity<List<PedidoResponseDto>> listarPorEstadoEntrega(@RequestParam boolean entregado) {
        return ResponseEntity.ok(pedidosService.listarPorEstadoEntrega(entregado));
    }

    @Operation(
        summary = "Listar pedidos por rango de fecha",
        description = "Filtra los pedidos creados entre las fechas 'desde' y 'hasta' (YYYY-MM-DD)"
    )
    @ApiResponse(responseCode = "200", description = "Listado por rango obtenido")
    @GetMapping("/rango-fecha")
    public ResponseEntity<List<PedidoResponseDto>> listarPorRangoFecha(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta
    ) {
        return ResponseEntity.ok(pedidosService.listarPorRangoFecha(desde, hasta));
    }

    @Operation(
        summary = "Actualizar pedido",
        description = "Actualiza descripción, dirección, usuario o boleta de un pedido existente"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Pedido actualizado"),
        @ApiResponse(responseCode = "404", description = "Pedido, usuario o boleta no encontrados", content = @Content(schema = @Schema(hidden = true)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<PedidoResponseDto> actualizarPedido(
            @PathVariable Long id,
            @Valid @RequestBody PedidoUpdateDto dto
    ) {
        return ResponseEntity.ok(pedidosService.actualizarPedido(id, dto));
    }

    @Operation(
        summary = "Actualizar estado de entrega",
        description = "Marca el pedido como entregado o pendiente y gestiona la fecha de entrega"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Estado de entrega actualizado"),
        @ApiResponse(responseCode = "404", description = "Pedido no encontrado", content = @Content(schema = @Schema(hidden = true)))
    })
    @PatchMapping("/{id}/entrega")
    public ResponseEntity<PedidoResponseDto> actualizarEntrega(
            @PathVariable Long id,
            @Valid @RequestBody PedidoEntregaDto dto
    ) {
        return ResponseEntity.ok(pedidosService.actualizarEntrega(id, dto));
    }

    @Operation(
        summary = "Eliminar pedido",
        description = "Elimina un pedido existente por su ID"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Pedido eliminado"),
        @ApiResponse(responseCode = "404", description = "Pedido no encontrado", content = @Content(schema = @Schema(hidden = true)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarPedido(@PathVariable Long id) {
        pedidosService.eliminarPedido(id);
        return ResponseEntity.noContent().build();
    }
}