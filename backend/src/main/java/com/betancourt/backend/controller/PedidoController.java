package com.betancourt.backend.controller;

import com.betancourt.backend.dto.EstadoPedidoRequest;
import com.betancourt.backend.model.Pedidos;
import com.betancourt.backend.repository.PedidoRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoRepository repositorio;

    public PedidoController(PedidoRepository repositorio) {
        this.repositorio = repositorio;
    }

    @GetMapping
    public List<Pedidos> listar() {
        return repositorio.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Pedidos crear(@Valid @RequestBody Pedidos datos) {
        datos.setId(null);
        datos.setEstado("Pendiente"); // un pedido recién hecho siempre es pendiente
        return repositorio.save(datos);
    }

    /** PATCH /api/pedidos/{id}/estado  con cuerpo { "estado": "Recibido" | "Cancelado" }. */
    @PatchMapping("/{id}/estado")
    public Pedidos cambiarEstado(@PathVariable Long id, @Valid @RequestBody EstadoPedidoRequest cuerpo) {
        Pedidos pedido = repositorio.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado"));

        // Igual que en el frontend: solo un pedido pendiente puede pasar a Recibido o Cancelado
        if (!"Pendiente".equals(pedido.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El pedido ya está " + pedido.getEstado().toLowerCase() + " y no puede cambiar de estado");
        }
        pedido.setEstado(cuerpo.estado());
        return repositorio.save(pedido);
    }
}
