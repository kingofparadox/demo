package com.example.demo.shared.sharedUserRol;

import com.example.demo.model.RolModel;

import jakarta.validation.constraints.NotBlank;

public record RolCreateDto(
    @NotBlank (message = "debe tener un nombre")
    String nombre
) {
    public  static RolModel createRol (RolCreateDto dto){
        return  new RolModel(null,dto.nombre);
    }
    public  static RolModel update (Long id,RolCreateDto dto){
        return  new RolModel(id,dto.nombre);
    }
    public  static RolCreateDto response (RolModel entity){
        return  new RolCreateDto(entity.getNombre());
    }
}
