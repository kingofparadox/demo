package com.example.demo.model;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.example.demo.shared.sharedDireccion.DireccionDto;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.FetchType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity 
@Table (name = "usuarios")
@Data 
@NoArgsConstructor 
@AllArgsConstructor 
@Builder
public class UserModel {
    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;
    @Column (nullable = false, unique = true, length = 250)
    private String correo;
    @Column(nullable = false)
    private String password;
    @Column (nullable = false)
    private String nombre;
    @Column (nullable = false)
    private String apellido;
    @Column (nullable = false)
    private String segundoNombre;
    @Column (nullable = false)
    private String segundoApellido;
    @ManyToOne (fetch = FetchType.EAGER)
    @JoinColumn (name = "rol_id",nullable = false)
    private RolModel rol;
    @JdbcTypeCode  (SqlTypes.JSON)
    @Column (name = "direccion", columnDefinition = "jsonb")
    private  DireccionDto direccion;

}
