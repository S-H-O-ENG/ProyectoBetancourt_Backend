package com.betancourt.backend.controller;

import com.betancourt.backend.dto.EstadoServicioRequest;
import com.betancourt.backend.model.Servicios;
import com.betancourt.backend.repository.ServicioRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/servicios")
public class ServicioController {

    private final ServicioRepository repositorio;

    public ServicioController(ServicioRepository repositorio) {
        this.repositorio = repositorio;
    }

    /** GET /api/servicios  o  GET /api/servicios?trabajador=trabajador 1 (para la pantalla del trabajador). */
    @GetMapping
    public List<Servicios> listar(@RequestParam(required = false) String trabajador) {
        return (trabajador == null || trabajador.isBlank())
                ? repositorio.findAll()
                : repositorio.findByTrabajador(trabajador);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Servicios crear(@Valid @RequestBody Servicios datos) {
        datos.setId(null);            // el frontend envía Date.now(); el id lo genera la base de datos
        datos.setEstado("Pendiente"); // un servicio nuevo siempre nace pendiente
        return repositorio.save(datos);
    }

    /** PATCH /api/servicios/{id}  con cuerpo { "estado": "Asignado" } */
    @PatchMapping("/{id}")
    public Servicios cambiarEstado(@PathVariable Long id, @Valid @RequestBody EstadoServicioRequest cuerpo) {
        Servicios servicio = repositorio.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Servicio no encontrado"));
        servicio.setEstado(cuerpo.estado());
        return repositorio.save(servicio);
    }
}
