//direccion del archivo
package com.betancourt.backend.model;

<<<<<<< HEAD
import com.betancourt.backend.domain.enums.UserRole;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
=======
//importaciones de librerias necesarias
import jakarta.persistence.Entity; //ESTA LIBRERIA ES PARA INDICAR QUE LA CLASE ES UNA ENTIDAD DE BASE DE DATOS
import jakarta.persistence.GeneratedValue; //ESTA LIBRERIA ES PARA INDICAR QUE EL VALOR DEL ID SE GENERA AUTOMATICAMENTE
import jakarta.persistence.GenerationType; //ESTA LIBRERIA ES PARA INDICAR EL TIPO DE GENERACION DEL ID
import jakarta.persistence.Id; //ESTA LIBRERIA ES PARA INDICAR QUE EL ATRIBUTO ES EL ID DE LA ENTIDAD
import jakarta.persistence.Table; //ESTA LIBRERIA ES PARA INDICAR EL NOMBRE DE LA TABLA EN LA BASE DE DATOS
>>>>>>> parent of a06dc91 (Merge branch 'Mabel_Chaparro/ModuloProveedores' into Develop)

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Usuario {
<<<<<<< HEAD

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(length = 30)
    private String phone;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private UserRole role;
=======
    @Id //id sirve para indicar que este atributo es el id de la entidad, osea que es el identificador unico de cada registro en la tabla
    @GeneratedValue(strategy = GenerationType.IDENTITY) //generatedvalue sirve para indicar que el valor del id se genera automaticamente, osea que no tenemos que asignarle un valor al id, sino que la base de datos lo hace por nosotros, y el strategy sirve para indicar el tipo de generacion del id, en este caso identity significa que el id se genera automaticamente y es unico para cada registro
    private Integer idusuario; //atributo idusuario es el id de la entidad, osea que es el identificador unico de cada registro en la tabla, y es de tipo integer porque es un numero entero
    private String nombre; //atributo nombre es el nombre del usuario, y es de tipo string porque es una cadena de caracteres
    private String apellido; //atributo apellido es el apellido del usuario, y es de tipo string porque es una cadena de caracteres
    private String telefono; //atributo telefono es el telefono del usuario, y es de tipo string porque aunque el telefono sean numros no se usan para hacer operaciones y muchas veces tienen codigos de pais y signos, por eso es mejor guaradlos como string
    private String correo; //atributo correo es el correo del usuario, y es de tipo string porque es una cadena de caracteres
    private String pass; //contra 
    private Boolean estado; //
>>>>>>> parent of a06dc91 (Merge branch 'Mabel_Chaparro/ModuloProveedores' into Develop)

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private ClientProfile clientProfile;

<<<<<<< HEAD
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private EmployeeProfile employeeProfile;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
=======
    public Usuario(Integer idusuario, String nombre, String apellido, String telefono, String correo, String pass, Boolean estado) {
        this.idusuario = idusuario;
        this.nombre = nombre;
        this.apellido = apellido;
        this.telefono = telefono;
        this.correo = correo;
        this.pass = pass;
        this.estado = estado;
    }

    
    //se generan los metodos getters y setters, estos metodos son los que nos permiten acceder a los atributos de la clase, osea que nos permiten obtener y modificar los valores de los atributos, estos metodos son necesarios porque los atributos son privados y no se pueden acceder directamente desde fuera de la clase, por eso necesitamos estos metodos para poder acceder a ellos

    public Integer getIdusuario() {
        return idusuario;
    }

    public void setIdusuario(Integer idusuario) {
        this.idusuario = idusuario;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getPass() {
        return pass;
    }

    public void setPass(String pass) {
        this.pass = pass;
    }

    public Boolean getEstado() {
        return estado;
    }

    public void setEstado(Boolean estado) {
        this.estado = estado;
    }

    
    
    
}
>>>>>>> parent of a06dc91 (Merge branch 'Mabel_Chaparro/ModuloProveedores' into Develop)

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}