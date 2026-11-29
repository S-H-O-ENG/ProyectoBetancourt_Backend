package com.betancourt.backend.controller;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.betancourt.backend.dto.LoginRequest;
import com.betancourt.backend.model.Usuario;
import com.betancourt.backend.repository.UsuarioRepository;
import com.betancourt.backend.security.JwtService;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private final UsuarioRepository usuarioRepository;
    private final JwtService jwtService;
    // Se inyecta la INTERFAZ PasswordEncoder (el bean de DataSeeder está declarado con ese tipo),
    // no la clase concreta BCryptPasswordEncoder.
    private final PasswordEncoder passwordEncoder;

    public AuthController(UsuarioRepository usuarioRepository,
                          JwtService jwtService,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {

        // Si React manda el JSON incompleto, respondemos 401 en vez de lanzar un error 500
        if (loginRequest.getCorreo() == null || loginRequest.getPassword() == null) {
            return ResponseEntity.status(401).body("Correo o contraseña incorrectos");
        }

        // UsuarioService guarda los correos en minúscula y sin espacios, así que normalizamos igual
        String email = loginRequest.getCorreo().trim().toLowerCase();

        Optional<Usuario> usuarioOpt = usuarioRepository.findByEmail(email);

        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();

            boolean passwordCorrecta = passwordEncoder.matches(loginRequest.getPassword(), usuario.getPasswordHash());

            if (passwordCorrecta && Boolean.TRUE.equals(usuario.getIsActive())) {
                String token = jwtService.generateToken(usuario.getEmail());

                // Mismas claves JSON que ya consume el frontend (token, mensaje, nombre, correo, role)
                Map<String, Object> response = new HashMap<>();
                response.put("token", token);
                response.put("mensaje", usuario.getFirstName());
                response.put("nombre", usuario.getFirstName());
                response.put("correo", usuario.getEmail());
                response.put("role", usuario.getRole().name());

                return ResponseEntity.ok(response);
            }
        }

        // Correo inexistente, contraseña incorrecta o usuario inactivo: mismo mensaje en los tres casos
        return ResponseEntity.status(401).body("Correo o contraseña incorrectos");
    }
}