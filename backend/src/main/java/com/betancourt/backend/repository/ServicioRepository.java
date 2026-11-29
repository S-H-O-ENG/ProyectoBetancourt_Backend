package com.betancourt.backend.repository;

import com.betancourt.backend.model.Servicios;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServicioRepository extends JpaRepository<Servicios, Long> {
    List<Servicios> findByTrabajador(String trabajador);
}
