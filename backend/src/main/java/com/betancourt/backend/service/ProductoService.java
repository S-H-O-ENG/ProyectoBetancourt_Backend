package com.betancourt.backend.service;

import com.betancourt.backend.dto.Inventario.ProductosRequestDTO;
import com.betancourt.backend.dto.Inventario.ProductosResponseDTO;
import com.betancourt.backend.model.Productos;
import com.betancourt.backend.repository.ProductosRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductoService {

    private final ProductosRepository productosRepository;

    public ProductoService(ProductosRepository productosRepository) {
        this.productosRepository = productosRepository;
    }
    //mocimientos productos, buscar y listar  
    @Transactional(readOnly = true)
    public List<ProductosResponseDTO> listarTodos() {
        return productosRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }
    //buscar por id
    @Transactional(readOnly = true)
    public ProductosResponseDTO obtenerPorId(Integer id) {
        Productos producto = productosRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado: " + id));
        return toResponse(producto);
    }
    //crear un producto
    @Transactional
    public ProductosResponseDTO crear(ProductosRequestDTO dto) {
        Productos producto = new Productos();
        aplicarDatos(producto, dto);
        return toResponse(productosRepository.save(producto));
    }
    //modificar el producto
    @Transactional
    public ProductosResponseDTO actualizar(Integer id, ProductosRequestDTO dto) {
        Productos producto = productosRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado: " + id));
        aplicarDatos(producto, dto);
        return toResponse(productosRepository.save(producto));
    }
    //eliminar un producto
    @Transactional
    public void eliminar(Integer id) {
        if (!productosRepository.existsById(id)) {
            throw new EntityNotFoundException("Producto no encontrado: " + id);
        }
        productosRepository.deleteById(id);
    }
    //guatdar los productos los metodos estan en productos requestDTO traer solo los get
    private void aplicarDatos(Productos producto, ProductosRequestDTO dto) {
        producto.setNombre(dto.getNombre());
        producto.setCantidad(dto.getCantidad());
        producto.setPrecio(dto.getPrecio());
        producto.setEstado(dto.getEstado());
    }
        //res (abreviatura de response, respuesta) es una instancia/objeto nuevo de ProductosResponseDTO
        //crea el producto vacio 
        //copia los datos de productos.java
        //autocompleta el stock "estado que lleva segun la cantidad"
    private ProductosResponseDTO toResponse(Productos producto) {
        ProductosResponseDTO res = new ProductosResponseDTO();
        res.setId(producto.getId_Producto());
        res.setNombre(producto.getNombre());
        res.setCantidad(producto.getCantidad());
        res.setPrecio(producto.getPrecio());
        res.setEstado(producto.getEstado());
        res.setStockMinimo(10);
        res.setTipoVehiculo("Moto, Carro");
        return res;
    }
}