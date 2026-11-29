package com.betancourt.backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "pedidos")
public class Pedidos {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Column(nullable = false)
    private String nombre;

    @NotBlank(message = "El apellido es obligatorio")
    @Column(nullable = false)
    private String apellido;

    @NotBlank(message = "El rol es obligatorio")
    @Column(nullable = false)
    private String rol;

    @NotBlank(message = "El proveedor es obligatorio")
    @Column(nullable = false)
    private String proveedor;

    @NotBlank(message = "El repuesto es obligatorio")
    @Column(nullable = false)
    private String repuesto;

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 1, message = "La cantidad mínima es 1")
    @Max(value = 100, message = "La cantidad máxima es 100")
    @Column(nullable = false)
    private Integer cantidad = 1;

    @NotBlank(message = "La importancia es obligatoria")
    @Pattern(regexp = "alta|media|baja", message = "Importancia no válida")
    @Column(nullable = false, length = 10)
    private String importancia;

    @NotBlank(message = "El método de pago es obligatorio")
    @Pattern(regexp = "transferencia|efectivo", message = "Método de pago no válido")
    @Column(nullable = false, length = 20)
    private String metodopago;

    // Valores: Pendiente, Recibido, Cancelado
    @Column(nullable = false, length = 20)
    private String estado = "Pendiente";

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
    public String getProveedor() { return proveedor; }
    public void setProveedor(String proveedor) { this.proveedor = proveedor; }
    public String getRepuesto() { return repuesto; }
    public void setRepuesto(String repuesto) { this.repuesto = repuesto; }
    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
    public String getImportancia() { return importancia; }
    public void setImportancia(String importancia) { this.importancia = importancia; }
    public String getMetodopago() { return metodopago; }
    public void setMetodopago(String metodopago) { this.metodopago = metodopago; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
