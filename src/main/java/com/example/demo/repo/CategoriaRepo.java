package com.example.demo.repo;



import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.CategoriaModel;

public interface CategoriaRepo extends JpaRepository<CategoriaModel, Long> {

    CategoriaModel findByNombre(String nombre);
    
} 
