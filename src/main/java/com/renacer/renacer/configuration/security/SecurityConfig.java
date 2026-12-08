package com.renacer.renacer.configuration.security;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor

public class SecurityConfig {

    private final AuthenticationProvider authenticationProvider;
    private final JwtUtils jwtUtils;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        return httpSecurity
                // Deshabilitar CSRF porque usamos JWT
                .csrf(csrf -> csrf.disable())
                // Configuración de autorización
                .authorizeHttpRequests(request -> {
                    // Endpoints públicos
                    request.requestMatchers(HttpMethod.POST, "/api/auth/**").permitAll();
                    request.requestMatchers(HttpMethod.GET, "/api/products/**").permitAll();
                    request.requestMatchers(HttpMethod.GET, "/api/fragrances/**").permitAll();
                    request.requestMatchers(HttpMethod.GET, "/api/faqs/**").permitAll();
                    // Reseñas: leerlas es público; escribir, ver la propia o borrar exige sesión
                    // y el servicio comprueba la compra y la autoría.
                    request.requestMatchers(HttpMethod.GET, "/api/reviews/product/*").permitAll();
                    request.requestMatchers(HttpMethod.GET, "/api/reviews/admin").hasAuthority("ADMIN");
                    request.requestMatchers("/api/reviews/**").authenticated();
                    // Webhook de Mercado Pago: lo llama MP sin token; el pago se verifica contra su API.
                    request.requestMatchers(HttpMethod.POST, "/api/payment/mp/notification").permitAll();

                    // Pedidos: listados y control solo admin. El resto exige sesión y el
                    // controlador comprueba que el pedido sea del usuario (o que sea admin).
                    request.requestMatchers(HttpMethod.GET, "/api/orders/", "/api/orders/paginated").hasAuthority("ADMIN");
                    request.requestMatchers(HttpMethod.PUT, "/api/orders/id/*/controlled/*").hasAuthority("ADMIN");
                    request.requestMatchers(HttpMethod.PUT, "/api/orders/id/*/status/*").hasAuthority("ADMIN");
                    request.requestMatchers("/api/orders/**").authenticated();

                    // Cupones: cualquier usuario con sesión puede comprobar un código; el resto es del admin.
                    request.requestMatchers(HttpMethod.GET, "/api/coupons/validate/*").authenticated();
                    request.requestMatchers("/api/coupons/**").hasAuthority("ADMIN");

                    // Direcciones: el listado completo solo admin; el resto con sesión y control de dueño.
                    request.requestMatchers(HttpMethod.GET, "/api/address/").hasAuthority("ADMIN");
                    request.requestMatchers("/api/address/**").authenticated();

                    // Endpoints protegidos ("/**" cubre también las rutas con id, p. ej. PUT /api/fragrances/{id})
                    // Fragrances
                    request.requestMatchers(HttpMethod.POST, "/api/fragrances/**").hasAuthority("ADMIN");
                    request.requestMatchers(HttpMethod.PUT, "/api/fragrances/**").hasAuthority("ADMIN");
                    request.requestMatchers(HttpMethod.DELETE, "/api/fragrances/**").hasAuthority("ADMIN");

                    // Preguntas frecuentes
                    request.requestMatchers(HttpMethod.POST, "/api/faqs/**").hasAuthority("ADMIN");
                    request.requestMatchers(HttpMethod.PUT, "/api/faqs/**").hasAuthority("ADMIN");
                    request.requestMatchers(HttpMethod.DELETE, "/api/faqs/**").hasAuthority("ADMIN");

                    // Products
                    request.requestMatchers(HttpMethod.POST, "/api/products/**").hasAuthority("ADMIN");
                    request.requestMatchers(HttpMethod.PUT, "/api/products/**").hasAuthority("ADMIN");
                    request.requestMatchers(HttpMethod.DELETE, "/api/products/**").hasAuthority("ADMIN");

                    // Users
                    // Listados de usuarios solo admin. Las búsquedas por email/username exigen
                    // sesión y el controlador solo deja ver los datos propios (o todo si es admin).
                    request.requestMatchers(HttpMethod.GET, "/api/users/", "/api/users/paginated").hasAuthority("ADMIN");
                    request.requestMatchers(HttpMethod.GET, "/api/users/**").authenticated();
                    request.requestMatchers(HttpMethod.PUT, "/api/users/*/role/*").hasAuthority("ADMIN");
                    request.requestMatchers(HttpMethod.PUT, "/api/users/*/active/*").hasAuthority("ADMIN");
                    request.requestMatchers(HttpMethod.PUT, "/api/users/**").authenticated();

                    // Cualquier otro endpoint debe estar autenticado
                    request.anyRequest().authenticated();
                })
                // Configuración general de seguridad
                .cors(Customizer.withDefaults())
                .httpBasic(basic -> basic.disable())
                .formLogin(page -> page.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationProvider(authenticationProvider)
                .addFilterBefore(new JwtTokenValidator(jwtUtils), BasicAuthenticationFilter.class)
                .build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration)
            throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public UrlBasedCorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("*"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Content-Type", "Authorization"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration); // Aplica esta configuración a todas las rutas
        return source;
    }
}