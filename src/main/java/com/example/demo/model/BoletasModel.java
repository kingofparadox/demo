package com.example.demo.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity 
@Table (name = "boletas")
@Getter 
@Setter 
@NoArgsConstructor 
@AllArgsConstructor 
@Builder 
public class BoletasModel {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne (fetch = FetchType.LAZY,optional = false)
    @JoinColumn (name= "usuario_id",nullable = false)
    private UserModel user;

    @Column(name = "fecha_emision", nullable = false)
    @Builder.Default
    private LocalDateTime fechaEmision = LocalDateTime.now();

    @Column(nullable = false, length = 30)
    @Builder.Default
    private String estado = "EMITIDA"; // EMITIDA, PAGADA, ANULADA

    @Column(nullable = false)
    @Builder.Default
    private Integer subtotal = 0;

    @Column(name = "descuento_total", nullable = false)
    @Builder.Default
    private Integer descuentoTotal = 0;

    @Column(nullable = false)
    @Builder.Default
    private Integer total = 0;

    @OneToMany(mappedBy = "boleta", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<BoletasDetallesModel> detalles = new ArrayList<>();

    public void agregarDetalle(BoletasDetallesModel detalle) {
        detalles.add(detalle);
        detalle.setBoleta(this);
    }
}
