package com.example.demo.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.model.BoletasModel;
import com.example.demo.model.PedidosModel;
import com.example.demo.model.UserModel;
import com.example.demo.repo.PedidosRepo;
import com.example.demo.shared.sharedDireccion.DireccionDto;
import com.example.demo.shared.sharedPedidos.PedidoCreateDto;
import com.example.demo.shared.sharedPedidos.PedidoEntregaDto;
import com.example.demo.shared.sharedPedidos.PedidoResponseDto;
import com.example.demo.shared.sharedPedidos.PedidoUpdateDto;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PedidosService {

    private final PedidosRepo pedidosRepo;
    private final UsuariosService usuariosService;
    private final BoletasService boletasService;

    @Transactional
    public PedidoResponseDto crearPedido(PedidoCreateDto dto) {
        UserModel usuario = usuariosService.buscarCorreo(dto.correoUsuario());
        if (usuario == null) {
            throw new EmptyResultDataAccessException("Usuario no encontrado: " + dto.correoUsuario(), 1);
        }

        // Ajusta este método al nombre exacto que exponga tu BoletasService para obtener la entidad
        BoletasModel boleta = boletasService.obtenerEntidadPorId(dto.boletaId());
        if (boleta == null) {
            throw new EmptyResultDataAccessException("Boleta no encontrada: " + dto.boletaId(), 1);
        }

        if (pedidosRepo.findByBoleta(boleta) != null) {
            throw new IllegalStateException("Ya existe un pedido asociado a la boleta ID: " + dto.boletaId());
        }

        DireccionDto direccionFinal = dto.direccion();
        PedidosModel pedido = dto.toEntity(usuario, boleta, direccionFinal);
        PedidosModel guardado = pedidosRepo.save(pedido);
        return PedidoResponseDto.fromEntity(guardado);
    }

    @Transactional(readOnly = true)
    public PedidoResponseDto obtenerPorId(Long id) {
        PedidosModel pedido = pedidosRepo.findById(id).orElse(null);
        if (pedido == null) {
            throw new EmptyResultDataAccessException("Pedido no encontrado: " + id, 1);
        }
        return PedidoResponseDto.fromEntity(pedido);
    }

    @Transactional(readOnly = true)
    public PedidoResponseDto obtenerPorBoletaId(Long boletaId) {
        PedidosModel pedido = pedidosRepo.findByBoleta_Id(boletaId);
        return pedido != null ? PedidoResponseDto.fromEntity(pedido) : null;
    }

    @Transactional(readOnly = true)
    public List<PedidoResponseDto> listarPorUsuario(String correo) {
        UserModel usuario = usuariosService.buscarCorreo(correo);
        if (usuario == null) {
            throw new EmptyResultDataAccessException("Usuario no encontrado: " + correo, 1);
        }
        return pedidosRepo.findByUsuarioOrderByFechaDesc(usuario)
                .stream()
                .map(PedidoResponseDto::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PedidoResponseDto> listarPorEstadoEntrega(boolean entregado) {
        return pedidosRepo.findByEntregadoOrderByFechaDesc(entregado)
                .stream()
                .map(PedidoResponseDto::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PedidoResponseDto> listarPorUsuarioYEntrega(String correo, boolean entregado) {
        UserModel usuario = usuariosService.buscarCorreo(correo);
        if (usuario == null) {
            throw new EmptyResultDataAccessException("Usuario no encontrado: " + correo, 1);
        }
        return pedidosRepo.findByUsuarioAndEntregadoOrderByFechaDesc(usuario, entregado)
                .stream()
                .map(PedidoResponseDto::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PedidoResponseDto> listarPorRangoFecha(LocalDate desde, LocalDate hasta) {
        LocalDateTime fechaDesde = desde.atStartOfDay();
        LocalDateTime fechaHasta = hasta.atTime(LocalTime.MAX);
        return pedidosRepo.findByFechaBetweenOrderByFechaDesc(fechaDesde, fechaHasta)
                .stream()
                .map(PedidoResponseDto::fromEntity)
                .toList();
    }

    @Transactional
    public PedidoResponseDto actualizarPedido(Long id, PedidoUpdateDto dto) {
        PedidosModel pedido = pedidosRepo.findById(id).orElse(null);
        if (pedido == null) {
            throw new EmptyResultDataAccessException("Pedido no encontrado: " + id, 1);
        }

        UserModel nuevoUsuario = null;
        if (dto.correoUsuario() != null && !dto.correoUsuario().isBlank()) {
            nuevoUsuario = usuariosService.buscarCorreo(dto.correoUsuario());
            if (nuevoUsuario == null) {
                throw new EmptyResultDataAccessException("Usuario no encontrado: " + dto.correoUsuario(), 1);
            }
        }

        BoletasModel nuevaBoleta = null;
        if (dto.boletaId() != null) {
            nuevaBoleta = boletasService.obtenerEntidadPorId(dto.boletaId());
            if (nuevaBoleta == null) {
                throw new EmptyResultDataAccessException("Boleta no encontrada: " + dto.boletaId(), 1);
            }
        }

        dto.applyToEntity(pedido, nuevoUsuario, nuevaBoleta);
        PedidosModel actualizado = pedidosRepo.save(pedido);
        return PedidoResponseDto.fromEntity(actualizado);
    }

    @Transactional
    public PedidoResponseDto actualizarEntrega(Long id, PedidoEntregaDto dto) {
        PedidosModel pedido = pedidosRepo.findById(id).orElse(null);
        if (pedido == null) {
            throw new EmptyResultDataAccessException("Pedido no encontrado: " + id, 1);
        }

        dto.applyToEntity(pedido);
        PedidosModel actualizado = pedidosRepo.save(pedido);
        return PedidoResponseDto.fromEntity(actualizado);
    }

    @Transactional
    public void eliminarPedido(Long id) {
        PedidosModel pedido = pedidosRepo.findById(id).orElse(null);
        if (pedido == null) {
            throw new EmptyResultDataAccessException("Pedido no encontrado: " + id, 1);
        }
        pedidosRepo.delete(pedido);
    }
}