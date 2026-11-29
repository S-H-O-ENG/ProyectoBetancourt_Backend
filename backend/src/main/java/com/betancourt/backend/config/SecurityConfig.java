package com.betancourt.backend.config;

import com.betancourt.backend.security.JwtAuthenticationFilter; // <-- Asegúrate de que este sea el nombre de tu filtro
import java.util.List;
 
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.http.HttpMethod;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity // <-- Necesario para que @PreAuthorize funcione en UsuarioController
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session ->
    session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
)
            .authorizeHttpRequests(auth -> auth
    .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

    // Login y documentación
    .requestMatchers(
        "/api/auth/login",
        "/swagger-ui.html",
        "/swagger-ui/**",
        "/v3/api-docs/**",
        "/v3/api-docs.yaml"
    ).permitAll()

    // Administracion de usuarios y trabajadores
    .requestMatchers("/api/v1/users/**", "/api/v1/workers/**")
        .hasRole("SUPER_ADMIN")

    // Proveedores y pedidos
    .requestMatchers("/api/v1/proveedores/**", "/api/pedidos/**")
        .hasAnyRole("SUPER_ADMIN", "ADMIN")

    // Clientes y vehículos
    .requestMatchers("/api/clientes/**", "/api/vehiculos/**")
        .hasAnyRole("SUPER_ADMIN", "ADMIN", "AUXILIAR")

    // Inventario
    .requestMatchers("/api/v1/inventario/**")
        .hasAnyRole("SUPER_ADMIN", "ADMIN", "ADMINISTRATIVO")

    // Servicios y asignaciones
    .requestMatchers("/api/v1/servicios/**", "/api/v1/asignaciones/**")
        .hasAnyRole("SUPER_ADMIN", "ADMIN", "MECANICO")

    // Cualquier otra petición requiere autenticación
    .anyRequest().authenticated()
)
.addFilterBefore(
    jwtAuthFilter,
    UsernamePasswordAuthenticationFilter.class
);
        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:5173"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}