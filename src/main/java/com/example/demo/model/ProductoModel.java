package com.example.demo.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity 
@Table (name = "productos")
@Data 
@NoArgsConstructor 
@AllArgsConstructor 
public class ProductoModel {
    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;
    @Column (nullable = false, unique = true)
    private String codigoBarras;
    @Column (nullable = false, unique = true)
    private String nombreProducto;
    @Column (nullable = false)
    private  Integer precio;
    @Column (nullable = false)
    private Integer stock;
    @Column (nullable = true)
    private Integer descuento;
    @ManyToOne (fetch = FetchType.EAGER)
    @JoinColumn (name = "categoria_id",nullable = false)
    private CategoriaModel categoria;
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "producto_imagenes",
            joinColumns = @JoinColumn(name = "producto_id")
    )
    @Column(name = "imagen_url", nullable = false)
    private List<String> imagenes = new ArrayList<>();
}
