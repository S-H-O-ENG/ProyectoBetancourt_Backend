package com.betancourt.backend.controller;

import com.betancourt.backend.dto.Vehiculos.VehiculoDTO;
import com.betancourt.backend.model.Clientes;
import com.betancourt.backend.model.Vehiculos;
import com.betancourt.backend.repository.ClientesRepository;
import com.betancourt.backend.repository.VehiculosRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/vehiculos")
@CrossOrigin(origins = "*")
public class VehiculosController {

    private final VehiculosRepository vehiculosRepository;
    private final ClientesRepository clientesRepository;

    public VehiculosController(VehiculosRepository vehiculosRepository,
                               ClientesRepository clientesRepository) {
        this.vehiculosRepository = vehiculosRepository;
        this.clientesRepository = clientesRepository;
    }

    private VehiculoDTO toDTO(Vehiculos v) {
        VehiculoDTO dto = new VehiculoDTO();
        dto.setId(v.getId());
        dto.setClienteId(v.getCliente() != null ? v.getCliente().getId() : null);
        dto.setTipoVehiculo(v.getTipoVehiculo());
        dto.setPlaca(v.getPlaca());
        dto.setMarca(v.getMarca());
        dto.setModelo(v.getModelo());
        dto.setColor(v.getColor());
        return dto;
    }

    @GetMapping
    public ResponseEntity<List<VehiculoDTO>> listarVehiculos() {
        List<VehiculoDTO> lista = vehiculosRepository.findAll()
                .stream()
                .map(this::toDTO)
                .toList();
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    public ResponseEntity<VehiculoDTO> obtenerPorId(@PathVariable Long id) {
        return vehiculosRepository.findById(id)
                .map(v -> ResponseEntity.ok(toDTO(v)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<VehiculoDTO> crearVehiculo(@RequestBody VehiculoDTO dto) {
        if (dto.getClienteId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El clienteId es obligatorio");
        }

        String placaNormalizada = dto.getPlaca() != null ? dto.getPlaca().trim().toUpperCase() : "";
        if (placaNormalizada.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La placa es obligatoria");
        }

        if (vehiculosRepository.existsByPlaca(placaNormalizada)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un vehículo con esa placa");
        }

        Clientes cliente = clientesRepository.findById(dto.getClienteId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente no encontrado"));

        Vehiculos vehiculo = new Vehiculos();
        vehiculo.setCliente(cliente);
        vehiculo.setTipoVehiculo(dto.getTipoVehiculo());
        vehiculo.setPlaca(placaNormalizada);
        vehiculo.setMarca(dto.getMarca());
        vehiculo.setModelo(dto.getModelo());
        vehiculo.setColor(dto.getColor());

        Vehiculos guardado = vehiculosRepository.save(vehiculo);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(guardado));
    }

    @PutMapping("/{id}")
    public ResponseEntity<VehiculoDTO> actualizarVehiculo(@PathVariable Long id,
                                                          @RequestBody VehiculoDTO dto) {
        return vehiculosRepository.findById(id)
                .map(existente -> {
                    String placaNormalizada = dto.getPlaca() != null ? dto.getPlaca().trim().toUpperCase() : "";
                    if (!placaNormalizada.isEmpty() && !placaNormalizada.equalsIgnoreCase(existente.getPlaca())) {
                        vehiculosRepository.findByPlaca(placaNormalizada).ifPresent(otro -> {
                            if (!otro.getId().equals(id)) {
                                throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe otro vehículo con esa placa");
                            }
                        });
                        existente.setPlaca(placaNormalizada);
                    }

                    if (dto.getClienteId() != null) {
                        Clientes cliente = clientesRepository.findById(dto.getClienteId())
                                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente no encontrado"));
                        existente.setCliente(cliente);
                    }

                    existente.setTipoVehiculo(dto.getTipoVehiculo());
                    existente.setMarca(dto.getMarca());
                    existente.setModelo(dto.getModelo());
                    existente.setColor(dto.getColor());

                    return ResponseEntity.ok(toDTO(vehiculosRepository.save(existente)));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarVehiculo(@PathVariable Long id) {
        if (!vehiculosRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        vehiculosRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}