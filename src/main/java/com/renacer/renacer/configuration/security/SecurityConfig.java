package com.renacer.renacer.configuration.security;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.renacer.renacer.users.services.UserDetailServiceImpl;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor

public class SecurityConfig {

    private final AuthenticationProvider authenticationProvider;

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

                    // Endpoints protegidos
                    // Fragrances
                    request.requestMatchers(HttpMethod.POST, "/api/fragrances/").hasRole("ADMIN");
                    request.requestMatchers(HttpMethod.PUT, "/api/fragrances/*").hasRole("ADMIN");
                    request.requestMatchers(HttpMethod.DELETE, "/api/fragrances/*").hasRole("ADMIN");

                    // Products
                    request.requestMatchers(HttpMethod.POST, "/api/products/").hasRole("ADMIN");
                    request.requestMatchers(HttpMethod.PUT, "/api/products/*").hasRole("ADMIN");
                    request.requestMatchers(HttpMethod.DELETE, "/api/products/*").hasRole("ADMIN");

                    // Users
                    request.requestMatchers(HttpMethod.GET, "/api/users/").hasRole("ADMIN");
                    request.requestMatchers(HttpMethod.GET, "/api/users/*").hasRole("ADMIN");
                    request.requestMatchers(HttpMethod.PUT, "/api/users/**").authenticated();

                    // Cualquier otro endpoint debe estar autenticado
                    request.anyRequest().authenticated();
                })
                // Configuración general de seguridad
                .cors(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationProvider(authenticationProvider)
                // .addFilterBefore(jwtAuthenticationFilter,
                // UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration)
            throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public AuthenticationProvider authenticationProvider(UserDetailServiceImpl userDetailServiceImpl) {
        DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider();
        authenticationProvider.setUserDetailsService(userDetailServiceImpl);
        authenticationProvider.setPasswordEncoder(passwordEncoder());
        return authenticationProvider;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UrlBasedCorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:8080"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Content-Type", "Authorization"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration); // Aplica esta configuración a todas las rutas
        return source;
    }
}