package com.betancourt.backend.service;

import com.betancourt.backend.domain.enums.EstadoCliente;
import com.betancourt.backend.dto.ClienteRequestDTO;
import com.betancourt.backend.dto.ClienteResponseDTO;
import com.betancourt.backend.dto.VehiculoDTO;
import com.betancourt.backend.exception.ResourceNotFoundException;
import com.betancourt.backend.model.Cliente;
import com.betancourt.backend.model.Vehiculo;
import com.betancourt.backend.repository.ClienteRepository;
import com.betancourt.backend.repository.VehiculoRepository;
import com.betancourt.backend.service.ClienteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class ClientesServiceImpl implements ClienteService {

    private final ClienteRepository clientesRepository;
    private final VehiculoRepository vehiculosRepository;

    public ClientesServiceImpl(ClienteRepository clientesRepository,
                               VehiculoRepository vehiculosRepository) {
        this.clientesRepository = clientesRepository;
        this.vehiculosRepository = vehiculosRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClienteResponseDTO> listarClientes() {
        return clientesRepository.findAll()
                .stream()
                .map(this::mapearAResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ClienteResponseDTO obtenerPorId(Long id) {
        Cliente cliente = clientesRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con id: " + id));
        return mapearAResponseDTO(cliente);
    }

    @Override
@Transactional
public ClienteResponseDTO guardarCliente(ClienteRequestDTO dto) {
    Cliente cliente = clientesRepository.findByCedula(dto.getCedula())
            .orElseGet(() -> {
                Cliente nuevo = new Cliente();
                nuevo.setCedula(dto.getCedula());
                nuevo.setNombre(dto.getNombre());
                nuevo.setApellido(dto.getApellido());
                nuevo.setTelefono(dto.getTelefono());
                nuevo.setCorreo(dto.getCorreo());
                nuevo.setEstado(dto.getEstado() != null ? dto.getEstado() : EstadoCliente.ACTIVO);
                return clientesRepository.save(nuevo);
            });

    if (dto.getPlaca() != null && !dto.getPlaca().isBlank()) {
        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setTipoVehiculo(dto.getTipoVehiculo());
        vehiculo.setPlaca(dto.getPlaca().trim().toUpperCase());
        vehiculo.setMarca(dto.getMarca());
        vehiculo.setModelo(dto.getModelo());
        vehiculo.setColor(dto.getColor());
        vehiculo.setCliente(cliente);
        vehiculosRepository.save(vehiculo);
    }

    return obtenerPorId(cliente.getId());
}

    @Override
    @Transactional
    public ClienteResponseDTO actualizarCliente(Long id, ClienteRequestDTO dto) {
        Cliente cliente = clientesRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con id: " + id));

        cliente.setCedula(dto.getCedula());
        cliente.setNombre(dto.getNombre());
        cliente.setApellido(dto.getApellido());
        cliente.setTelefono(dto.getTelefono());
        cliente.setCorreo(dto.getCorreo());
        if (dto.getEstado() != null) {
            cliente.setEstado(dto.getEstado());
        }

        Cliente actualizado = clientesRepository.save(cliente);
        return mapearAResponseDTO(actualizado);
    }

    @Override
    @Transactional
    public ClienteResponseDTO cambiarEstado(Long id, EstadoCliente estado) {
        Cliente cliente = clientesRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con id: " + id));
        cliente.setEstado(estado);
        return mapearAResponseDTO(clientesRepository.save(cliente));
    }

    @Override
    @Transactional
    public void eliminarCliente(Long id) {
        if (!clientesRepository.existsById(id)) {
            throw new ResourceNotFoundException("Cliente no encontrado con id: " + id);
        }
        clientesRepository.deleteById(id);
    }

    private ClienteResponseDTO mapearAResponseDTO(Clientes cliente) {
        ClienteResponseDTO response = new ClienteResponseDTO();
        response.setId(cliente.getId());
        response.setCedula(cliente.getCedula());
        response.setNombre(cliente.getNombre());
        response.setApellido(cliente.getApellido());
        response.setTelefono(cliente.getTelefono());
        response.setCorreo(cliente.getCorreo());
        response.setEstado(cliente.getEstado());

        List<VehiculoDTO> vehiculosDTO = new ArrayList<>();
        if (cliente.getVehiculos() != null) {
            for (Vehiculo v : cliente.getVehiculos()) {
                VehiculoDTO vDto = new VehiculoDTO();
                vDto.setId(v.getId());
                vDto.setTipoVehiculo(v.getTipoVehiculo());
                vDto.setPlaca(v.getPlaca());
                vDto.setMarca(v.getMarca());
                vDto.setModelo(v.getModelo());
                vDto.setColor(v.getColor());
                vehiculosDTO.add(vDto);
            }
        }
        response.setVehiculos(vehiculosDTO);
        return response;
    }
}