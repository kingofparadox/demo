package com.example.demo.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.demo.error.ResourceNotFoundException;
import com.example.demo.model.BoletasDetallesModel;
import com.example.demo.model.BoletasModel;
import com.example.demo.model.UserModel;
import com.example.demo.repo.BoletasRepo;
import com.example.demo.repo.DetalleBoletaRepo;
import com.example.demo.shared.sharedBoleta.BoletaDetalleDto;
import com.example.demo.shared.sharedBoleta.BoletaResponseDto;
import com.example.demo.shared.sharedCategoriaProducto.ProdctoPedido;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BoletasService {

    private final DetalleBoletaRepo detalleBoletaRepo;
    private  final BoletasRepo boletaRepo;
    private  final DetalleBoletaRepo detallesBoletasRepo;
    private  final ProductosService productosServi;
    private  final UsuariosService usuariosServi;

    @Transactional
    //inficiente pero se arregan em 1,5
    public BoletaResponseDto create (List<ProdctoPedido> pedido, String conrreo){
        UserModel user =usuariosServi.buscarCorreo(conrreo);
        List<BoletasDetallesModel> listaDetalles = new ArrayList<>();
        for (ProdctoPedido prodctoPedido : pedido) {
            productosServi.actualizarStock(prodctoPedido.cantidad(),prodctoPedido.codigoBarras());
            listaDetalles.add(BoletaDetalleDto.toEntity(
                productosServi.bucarporCodigobarras(prodctoPedido.codigoBarras()), 
                prodctoPedido.cantidad()));
        }
        int subtotal = 0;
        int descuento = 0;
        for (BoletasDetallesModel detalle : listaDetalles) {
            subtotal += detalle.getSubtotal(); 
            descuento += detalle.getDescuento();                             
        }
        BoletasModel boleta = BoletaResponseDto.toEntity(subtotal, user);
        boleta.setDescuentoTotal(descuento);
        boleta.setSubtotal(subtotal);
        boleta.setTotal(subtotal-descuento);
        for (BoletasDetallesModel boletasDetallesModel : listaDetalles) {
            boleta.agregarDetalle(boletasDetallesModel);
        }
        return BoletaResponseDto.fromEntity(  boletaRepo.save(boleta));
    }

    @Transactional
    public BoletaResponseDto confirmarPago(Long boletaId, Integer montoPagado) {
        BoletasModel boleta = boletaRepo.findById(boletaId)
                .orElseThrow(() -> new EmptyResultDataAccessException("Boleta no encontrada: " + boletaId, 1));
        if ("PAGADA".equalsIgnoreCase(boleta.getEstado())) {
            return BoletaResponseDto.fromEntity(boleta);
        }
        if ("ANULADA".equalsIgnoreCase(boleta.getEstado())) {
            throw new IllegalStateException("No se puede confirmar el pago de una boleta anulada");
        }
        if (montoPagado != null && !montoPagado.equals(boleta.getTotal())) {
            throw new IllegalArgumentException(
                    "El monto pagado (" + montoPagado + ") no coincide con el total de la boleta (" + boleta.getTotal() + ")"
            );
        }
        boleta.setEstado("PAGADA");
        BoletasModel guardada = boletaRepo.save(boleta);
        return BoletaResponseDto.fromEntity(guardada);
    }

    @Transactional
    public BoletaResponseDto anularBoleta(Long boletaId) {
        BoletasModel boleta = boletaRepo.findById(boletaId)
                .orElseThrow(() -> new EmptyResultDataAccessException("Boleta no encontrada: " + boletaId, 1));
        if ("ANULADA".equals(boleta.getEstado())) {
            return BoletaResponseDto.fromEntity(boleta);
        }
        if ("PAGADA".equals(boleta.getEstado())) {
            throw new IllegalStateException("No se puede anular una boleta que ya está PAGADA, si se hizo un renvolso elimine la boleta");
        }
        if (!"EMITIDA".equals(boleta.getEstado())) {
            throw new IllegalStateException("Solo se pueden anular boletas en estado EMITIDA. Estado actual: " + boleta.getEstado());
        }
        boleta.setEstado("ANULADA");
        BoletasModel guardada = boletaRepo.save(boleta);
        return BoletaResponseDto.fromEntity(guardada);
}

    @Transactional(readOnly = true)
    public List<BoletaResponseDto> boletasUser(String correo){
        UserModel user= usuariosServi.buscarCorreo(correo);
        List<BoletaResponseDto>boletas=  boletaRepo.findByUser(user)
            .stream().map(BoletaResponseDto::fromEntity).toList();
        if (boletas.size() ==0 ) {
            throw new ResourceNotFoundException(
                "no tienes boletas este usuario no compra");
        }
        return boletas;
    }

    @Transactional
    public void eliminarBoleta(Long boletaId) {
        BoletasModel boleta = boletaRepo.findById(boletaId)
                .orElseThrow(() -> new EmptyResultDataAccessException("Boleta no encontrada: " + boletaId, 1));
        String estado = boleta.getEstado();
        boolean sePuedeBorrar = "ANULADA".equals(estado) || "EMITIDA".equals(estado);
        if (!sePuedeBorrar) {
            throw new IllegalStateException(
                    "Solo se pueden borrar boletas en estado ANULADA o EMITIDA. Estado actual: " + estado
            );
        }
    boletaRepo.delete(boleta);
}
    @Transactional(readOnly = true)
    public List<BoletaResponseDto> boletasPagadasPorTotalDescEnRango(LocalDateTime inicio, LocalDateTime fin) {
        return boletaRepo.findByEstadoAndFechaEmisionBetweenOrderByTotalDesc("PAGADA", inicio, fin)
            .stream()
            .map(BoletaResponseDto::fromEntity)
            .toList();
}   
@Transactional(readOnly = true)
    public List<DetalleBoletaRepo.ProductoVendidoResumen> topProductosMasVendidos(int limite) {
        int tamano = limite > 0 ? limite : 5;
        return detallesBoletasRepo.findTopProductosMasVendidos(PageRequest.of(0, tamano));
    }

    @Transactional(readOnly = true)
    public List<DetalleBoletaRepo.ProductoVendidoResumen> topProductosEnRango(
            LocalDate desde,
            LocalDate hasta,
            int limite
    ) {
        int tamano = limite > 0 ? limite : 5;
        LocalDateTime fechaDesde = desde.atStartOfDay();
        LocalDateTime fechaHasta = hasta.atTime(LocalTime.MAX);

        return detalleBoletaRepo.findTopProductosEnRango(
                fechaDesde,
                fechaHasta,
                PageRequest.of(0, tamano)
        );
    }

    //no ir al controler

    @Transactional(readOnly = true)
    public BoletasModel obtenerEntidadPorId(Long id){
        BoletasModel boleta  = boletaRepo.findById(id).orElseThrow(() 
            -> new EmptyResultDataAccessException("Boleta no encontrada: " , 1));
        return  boleta;
    }

}
