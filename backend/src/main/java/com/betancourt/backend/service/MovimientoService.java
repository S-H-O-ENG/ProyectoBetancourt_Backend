package com.betancourt.backend.service;

import com.betancourt.backend.dto.Inventario.MovimientosResponseDTO;
import com.betancourt.backend.model.Movimientos;
import com.betancourt.backend.model.Productos;
import com.betancourt.backend.repository.MovimientosRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MovimientoService {

    private final MovimientosRepository movimientosRepository;

    public MovimientoService(MovimientosRepository movimientosRepository) {
        this.movimientosRepository = movimientosRepository;
    }

    @Transactional //sirve para la trazabilidad de los movimientos 
    public void registrarMovimiento(Productos producto, String tipo, Integer cantidad, String detalle) {
        Movimientos mov = new Movimientos();
        mov.setProducto(producto);
        mov.setNombreProducto(producto != null ? producto.getNombre() : null);
        mov.setTipo(tipo);
        mov.setCantidad(cantidad);
        mov.setDetalle(detalle);
        mov.setFecha(LocalDateTime.now());
        movimientosRepository.save(mov);
    }
    //aqui listamos los movimientos para listar en fecha decendente
    @Transactional(readOnly = true)
    public List<MovimientosResponseDTO> listarTodos() {
        return movimientosRepository.findAllByOrderByFechaDesc().stream()
                .map(this::toResponse)
                .toList();
    }
    //llamamos los get and set de movimientosResponse buscando que no esten vacios por id o nombre, tipo fecha 
    private MovimientosResponseDTO toResponse(Movimientos mov) {
        MovimientosResponseDTO dto = new MovimientosResponseDTO();
        dto.setId(mov.getId_Movimiento());
        dto.setProductoId(mov.getProducto() != null ? mov.getProducto().getId_Producto() : null);
        dto.setProductoNombre(
                mov.getProducto() != null && mov.getProducto().getNombre() != null
                        ? mov.getProducto().getNombre()
                        : mov.getNombreProducto()
        );
        dto.setTipo(mov.getTipo());
        dto.setCantidad(mov.getCantidad());
        dto.setDetalle(mov.getDetalle());
        dto.setFecha(mov.getFecha());
        return dto;
    }
}