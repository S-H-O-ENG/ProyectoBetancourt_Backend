package com.betancourt.backend.controller;

import com.betancourt.backend.dto.Inventario.MovimientosResponseDTO;
import com.betancourt.backend.service.MovimientoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/movimientos") //el v1 es version del API 1 
public class MovimientosController {

    private final MovimientoService movimientoService;

    public MovimientosController(MovimientoService movimientoService) {
        this.movimientoService = movimientoService;
    }

    @GetMapping
    public ResponseEntity<List<MovimientosResponseDTO>> listar() {
        return ResponseEntity.ok(movimientoService.listarTodos());
    }
}