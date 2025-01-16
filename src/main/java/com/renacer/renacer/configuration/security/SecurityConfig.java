package com.renacer.renacer.configuration.security;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.renacer.renacer.error.exceptions.NotFoundException;
import com.renacer.renacer.users.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor

public class SecurityConfig {

    private final AuthenticationProvider authenticationProvider;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final UserRepository userRepository;
    @Bean
    @Order(0)
    public SecurityFilterChain securityFilterChainPublic(HttpSecurity httpSecurity) throws Exception {

        return httpSecurity
        .csrf(csrf -> csrf.disable())
        .cors(Customizer.withDefaults())
        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authenticationProvider(authenticationProvider)
        .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .authorizeHttpRequests(request -> {

                    // PUBLIC ENDPOINTS
                    // AUTH
                    request.requestMatchers(HttpMethod.POST, "/api/auth/**").permitAll();
                    // PRODUCTS
                    request.requestMatchers(HttpMethod.GET, "/api/products/**").permitAll();
                    // FRAGRANCES
                    request.requestMatchers(HttpMethod.GET, "/api/fragrances/**").permitAll();

                })
                .securityMatcher("/api/auth/**", "/api/products/**", "/api/fragrances/**")

                .build();

    }

    @Bean
    @Order(1)
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {

        return httpSecurity

                .authorizeHttpRequests(request -> {

                    // FRAGRANCES
                    request.requestMatchers(HttpMethod.POST, "/api/fragrances/").hasRole("ADMIN");
                    request.requestMatchers(HttpMethod.PUT, "/api/fragrances/*").hasRole("ADMIN");
                    request.requestMatchers(HttpMethod.DELETE, "/api/fragrances/*").hasRole("ADMIN");

                    // PRODUCTS

                    request.requestMatchers(HttpMethod.POST, "/api/products/").hasRole("ADMIN");
                    request.requestMatchers(HttpMethod.PUT, "/api/products/*").hasRole("ADMIN");
                    request.requestMatchers(HttpMethod.DELETE, "/api/products/*").hasRole("ADMIN");

                    // USERS
                    request.requestMatchers(HttpMethod.GET, "/api/users/").hasRole("ADMIN");
                    request.requestMatchers(HttpMethod.GET, "/api/users/*").hasRole("ADMIN");
                    request.requestMatchers(HttpMethod.PUT, "/api/users/**").authenticated();

                    // Denegar cualquier otra solicitud no configurada
                    request.anyRequest().authenticated();
                })

                .build();

    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration)
            throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider();
        authenticationProvider.setUserDetailsService(userDetailsService());
        authenticationProvider.setPasswordEncoder(passwordEncoder());
        return authenticationProvider;
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return username -> userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User", username));
    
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