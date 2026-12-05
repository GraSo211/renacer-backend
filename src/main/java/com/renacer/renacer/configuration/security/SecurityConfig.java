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
                    request.requestMatchers(HttpMethod.GET, "/api/address/**").permitAll();
                    request.requestMatchers(HttpMethod.POST, "/api/address/**").permitAll();
                    request.requestMatchers(HttpMethod.PUT, "/api/address/**").permitAll();
                    request.requestMatchers(HttpMethod.DELETE, "/api/address/**").permitAll();
                    request.requestMatchers(HttpMethod.GET, "/api/orders/**").permitAll();
                    request.requestMatchers(HttpMethod.POST, "/api/orders/**").permitAll();
                    request.requestMatchers(HttpMethod.PUT, "/api/orders/**").permitAll();
                    request.requestMatchers(HttpMethod.DELETE, "/api/orders/**").permitAll();
                    request.requestMatchers(HttpMethod.POST, "/api/payment/mp/**").permitAll();

                    // Endpoints protegidos ("/**" cubre también las rutas con id, p. ej. PUT /api/fragrances/{id})
                    // Fragrances
                    request.requestMatchers(HttpMethod.POST, "/api/fragrances/**").hasAuthority("ADMIN");
                    request.requestMatchers(HttpMethod.PUT, "/api/fragrances/**").hasAuthority("ADMIN");
                    request.requestMatchers(HttpMethod.DELETE, "/api/fragrances/**").hasAuthority("ADMIN");

                    // Products
                    request.requestMatchers(HttpMethod.POST, "/api/products/**").hasAuthority("ADMIN");
                    request.requestMatchers(HttpMethod.PUT, "/api/products/**").hasAuthority("ADMIN");
                    request.requestMatchers(HttpMethod.DELETE, "/api/products/**").hasAuthority("ADMIN");

                    // Users
                    request.requestMatchers(HttpMethod.GET, "/api/users/").hasAuthority("ADMIN");

                    request.requestMatchers(HttpMethod.GET, "/api/users/*").authenticated();
                    request.requestMatchers(HttpMethod.PUT, "/api/users/*/role/*").hasAuthority("ADMIN");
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