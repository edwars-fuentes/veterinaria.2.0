package cl.veterinaria.registro.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // Autenticación, registro y documentación
                        .requestMatchers(
                                "/api/auth/login",
                                "/api/usuarios/registro",
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html"
                        ).permitAll()

                        // Catálogo público de mascotas en adopción
                        .requestMatchers(HttpMethod.GET, "/api/mascotas", "/api/mascotas/**")
                        .permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/mascotas", "/api/mascotas/**")
                        .hasAnyRole("OFICINISTA", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/mascotas/**")
                        .hasAnyRole("OFICINISTA", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/mascotas/**")
                        .hasAnyRole("ADMIN")

                        // Catálogo público de productos y gestión interna
                        .requestMatchers(HttpMethod.GET, "/api/productos", "/api/productos/**")
                        .permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/productos", "/api/productos/**")
                        .hasAnyRole("OFICINISTA", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/productos/**")
                        .hasAnyRole("OFICINISTA", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/productos/**")
                        .hasAnyRole("ADMIN")

                        // Solicitudes de adopción
                        .requestMatchers(HttpMethod.POST, "/api/adopciones")
                        .authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/adopciones", "/api/adopciones/**")
                        .hasAnyRole("OFICINISTA", "TRABAJADOR", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/adopciones/**")
                        .hasAnyRole("OFICINISTA", "TRABAJADOR", "ADMIN")

                        // Formulario de contacto
                        .requestMatchers(HttpMethod.POST, "/api/formulario-contacto")
                        .permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/formulario-contacto/mis-mensajes")
                        .authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/formulario-contacto")
                        .hasAnyRole("OFICINISTA", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/formulario-contacto/**")
                        .hasAnyRole("OFICINISTA", "ADMIN")

                        // Mascotas registradas / atenciones
                        .requestMatchers(HttpMethod.POST, "/api/mascotas-registradas")
                        .permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/mascotas-registradas/mis-mascotas")
                        .authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/mascotas-registradas")
                        .hasAnyRole("OFICINISTA", "TRABAJADOR", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/mascotas-registradas/**")
                        .hasAnyRole("OFICINISTA", "TRABAJADOR", "ADMIN")

                        // Gestión de usuarios (restringida a administración/oficina)
                        .requestMatchers(HttpMethod.GET, "/api/usuarios", "/api/usuarios/**")
                        .hasAnyRole("OFICINISTA", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/usuarios/**")
                        .hasAnyRole("OFICINISTA", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/usuarios/**")
                        .hasAnyRole("ADMIN","OFICINISTA")
                        // Compras de productos (historial usuario + gestión admin)
                        .requestMatchers(HttpMethod.POST, "/api/compras-productos")
                        .authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/compras-productos/mis-compras")
                        .authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/compras-productos")
                        .hasAnyRole("OFICINISTA", "TRABAJADOR", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/compras-productos/**")
                        .hasAnyRole("OFICINISTA", "TRABAJADOR", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/adopciones/mis-adopciones")
                        .authenticated()

                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("*"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}