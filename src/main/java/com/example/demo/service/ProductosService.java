package com.example.demo.service;

import java.util.List;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.model.CategoriaModel;
import com.example.demo.model.ProductoModel;
import com.example.demo.repo.CategoriaRepo;
import com.example.demo.repo.ProductosRepo;
import com.example.demo.shared.sharedCategoriaProducto.CategoriaResponseDto;
import com.example.demo.shared.sharedCategoriaProducto.ProductoRequestDto;
import com.example.demo.shared.sharedCategoriaProducto.ProductoResponseDto;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductosService {
    
    private  final ProductosRepo productoRepo;
    private  final CategoriaRepo categoriaRepo;


    //CaTegorias
    @Transactional
    public CategoriaResponseDto crear(CategoriaResponseDto dto){
        CategoriaModel categoSave= categoriaRepo.save(CategoriaResponseDto.createEntity(dto));
        return  CategoriaResponseDto.responseDto(categoSave);
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponseDto> listaCategoria(){
        List<CategoriaModel>categorias= categoriaRepo.findAll();
        if (categorias.size() == 0||categorias==null){
            throw new EmptyResultDataAccessException("no tenemos categorias en la bd", 1);
        }
        return categorias.stream()
            .map(CategoriaResponseDto::responseDto)
            .toList();
    }

    @Transactional
    public CategoriaResponseDto update(String nombre, CategoriaResponseDto dto) {
        CategoriaModel existente = categoriaRepo.findByNombre(nombre);
        if (existente == null) {
            throw new EmptyResultDataAccessException("la categoria " + nombre + " no existe", 1);
        }

        CategoriaModel actualizada = categoriaRepo.save(
                CategoriaResponseDto.updateEntity(dto, existente.getId())
        );
        return CategoriaResponseDto.responseDto(actualizada);
    }

    @Transactional
    public void eliminarCategoria(String nombre) {
        CategoriaModel existente = categoriaRepo.findByNombre(nombre);
        if (existente == null) {
            throw new EmptyResultDataAccessException("categoria " + nombre + " no encontrada", 1);
        }
        categoriaRepo.delete(existente);
    }

    // --- PRODUCTOS ---

    @Transactional
    public ProductoResponseDto crearProducto(ProductoRequestDto dto) {
        CategoriaModel categoria = categoriaRepo.findByNombre(dto.categoria());
        if (categoria == null) {
            throw new EmptyResultDataAccessException("categoria " + dto.categoria() + " no encontrada", 1);
        }
        ProductoModel guardado = productoRepo.save(dto.toEntity(categoria));
        return ProductoResponseDto.fromEntity(guardado);
    }

    @Transactional(readOnly = true)
    public List<ProductoResponseDto> listarProductos() {
        return productoRepo.findAll().stream()
                .map(ProductoResponseDto::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductoResponseDto> listarProductosPorCategoria(String nombreCategoria) {
        CategoriaModel categoria = categoriaRepo.findByNombre(nombreCategoria);
        if (categoria == null) {
            throw new EmptyResultDataAccessException("categoria " + nombreCategoria + " no encontrada", 1);
        }
        return productoRepo.findByCategoria(categoria).stream()
                .map(ProductoResponseDto::fromEntity)
                .toList();
    }

    @Transactional
    public ProductoResponseDto actualizarProducto(Long id, ProductoRequestDto dto) {
        ProductoModel producto = productoRepo.findById(id)
                .orElseThrow(() -> new EmptyResultDataAccessException("producto con id " + id + " no encontrado", 1));
        CategoriaModel nuevaCategoria = null;
        if (dto.categoria() != null && !dto.categoria().isBlank()) {
            nuevaCategoria = categoriaRepo.findByNombre(dto.categoria());
            if (nuevaCategoria == null) {
                throw new EmptyResultDataAccessException("categoria " + dto.categoria() + " no encontrada", 1);
            }
        }
        dto.applyToEntity(producto, nuevaCategoria);
        return ProductoResponseDto.fromEntity(productoRepo.save(producto));
    }

    @Transactional
    public void eliminarProducto(Long id) {
        ProductoModel producto = productoRepo.findById(id)
                .orElseThrow(() -> new EmptyResultDataAccessException("producto con id " + id + " no encontrado", 1));
        productoRepo.delete(producto);
    }

    @Transactional 
    public ProductoResponseDto actualizarStock(Integer cantidad, String codigoBarras){
        ProductoModel producto =productoRepo.findByCodigoBarras(codigoBarras);
        if(producto == null){
            throw new EmptyResultDataAccessException("Producto con codigo de barras  " + codigoBarras + " no encontrado", 1);
        }
        if (cantidad == null || cantidad <= 0) {
        throw new IllegalArgumentException("La cantidad a descontar debe ser mayor que 0");
        }
        int stockActual = producto.getStock() != null ? producto.getStock() : 0;
        if (stockActual < cantidad) {
            throw new IllegalStateException(
                    "Stock insuficiente para " + codigoBarras + ". Disponible: " + stockActual + ", solicitado: " + cantidad
            );
        }
        int nuevoStock = stockActual - cantidad;
        producto.setStock(nuevoStock);
        return ProductoResponseDto.fromEntity(productoRepo.save( producto));
    }

    // no expeoner al controller
    @Transactional
    public  ProductoModel bucarporCodigobarras(String codigo){
        ProductoModel produc= productoRepo.findByCodigoBarras(codigo);
        if (produc == null){
            throw new EmptyResultDataAccessException("codigo de barras inexistente en bd ", 1);
        }
        return produc;
    }
}
