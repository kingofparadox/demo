package com.example.demo.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.CategoriaModel;
import com.example.demo.model.ProductoModel;

public interface ProductosRepo extends JpaRepository<ProductoModel,Long> {
    List<ProductoModel> findByCategoria(CategoriaModel ca);
    ProductoModel findByCodigoBarras(String codigoBarras);
    ProductoModel findByNombreProducto(String nombre);
}
