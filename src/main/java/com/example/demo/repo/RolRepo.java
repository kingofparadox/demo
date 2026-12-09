package com.example.demo.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.RolModel;

public interface RolRepo extends JpaRepository<RolModel,Long> {
    
    RolModel findByNombre(String nombre);
}
