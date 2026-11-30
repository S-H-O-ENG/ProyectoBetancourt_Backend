package com.betancourt.backend.repository;

import com.betancourt.backend.model.Movimientos;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovimientosRepository extends JpaRepository<Movimientos, Integer> {
    List<Movimientos> findAllByOrderByFechaDesc();
}