package com.example.demo.shared.sharedCategoriaProducto;

import com.example.demo.model.CategoriaModel;

public record CategoriaResponseDto(
    String nombre
) {
    public  static  CategoriaModel createEntity(CategoriaResponseDto dto){
        return  new CategoriaModel(null, dto.nombre());
    }
    public  static CategoriaModel updateEntity (CategoriaResponseDto dto, Long id){
        return  new CategoriaModel(id,dto.nombre);
    }
    public  static  CategoriaResponseDto responseDto (CategoriaModel entity){
        return  new CategoriaResponseDto (entity.getNombre());
    }

}
