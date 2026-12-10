package com.example.demo.repo;

import java.time.LocalDateTime;
import java.util.List;
 import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.model.BoletasDetallesModel;

public interface DetalleBoletaRepo extends JpaRepository<BoletasDetallesModel,Long> {
record ProductoVendidoResumen(
            Long productoId,
            String nombreProducto,
            Long totalUnidadesVadidas, // o totalUnidadesVendidas
            Long totalRecaudado
    ) {}

    @Query("""
            SELECT new tu.paquete.real.DetalleBoletaRepo$ProductoVendidoResumen(
                d.producto.id,
                d.nombreProducto,
                SUM(d.cantidad),
                SUM(d.subtotal - d.descuento)
            )
            FROM BoletasDetallesModel d
            WHERE d.boleta.estado = 'PAGADA'
            GROUP BY d.producto.id, d.nombreProducto
            ORDER BY SUM(d.cantidad) DESC
            """)
    List<ProductoVendidoResumen> findTopProductosMasVendidos(Pageable pageable);

    @Query("""
            SELECT new tu.paquete.real.DetalleBoletaRepo$ProductoVendidoResumen(
                d.producto.id,
                d.nombreProducto,
                SUM(d.cantidad),
                SUM(d.subtotal - d.descuento)
            )
            FROM BoletasDetallesModel d
            WHERE d.boleta.estado = 'PAGADA'
            AND d.boleta.fechaEmision BETWEEN :desde AND :hasta
            GROUP BY d.producto.id, d.nombreProducto
            ORDER BY SUM(d.cantidad) DESC
            """)
    List<ProductoVendidoResumen> findTopProductosEnRango(
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta,
            Pageable pageable
    );

}

