package com.renacer.renacer.configuration.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfiguration {

    private final AuthenticationProvider authenticationProvider;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        return httpSecurity
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(registry -> {
                    // AUTH
                    registry.requestMatchers(HttpMethod.POST, "/api/auth/*").permitAll();

                    // FRAGRANCES
                    registry.requestMatchers(HttpMethod.GET, "/api/fragrances/").permitAll();
                    registry.requestMatchers(HttpMethod.GET, "/api/fragrances/*").permitAll();
                    registry.requestMatchers(HttpMethod.POST, "/api/fragrances/").hasRole("ADMIN");
                    registry.requestMatchers(HttpMethod.PUT, "/api/fragrances/*").hasRole("ADMIN");
                    registry.requestMatchers(HttpMethod.DELETE, "/api/fragrances/*").hasRole("ADMIN");

                    // PRODUCTS
                    registry.requestMatchers(HttpMethod.GET, "/api/products/").permitAll();
                    registry.requestMatchers(HttpMethod.GET, "/api/products/*").permitAll();
                    registry.requestMatchers(HttpMethod.POST, "/api/products/").hasRole("ADMIN");
                    registry.requestMatchers(HttpMethod.PUT, "/api/products/*").hasRole("ADMIN");
                    registry.requestMatchers(HttpMethod.DELETE, "/api/products/*").hasRole("ADMIN");

                    // USERS
                    registry.requestMatchers(HttpMethod.GET, "/api/users/").hasRole("ADMIN");
                    registry.requestMatchers(HttpMethod.GET, "/api/users/*").hasRole("ADMIN");
                    registry.requestMatchers(HttpMethod.PUT, "/api/users/*").authenticated();

                    // Denegar cualquier otra solicitud no configurada
                    registry.anyRequest().permitAll();
                })
                .sessionManagement(
                        sessionManager -> sessionManager.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationProvider(authenticationProvider)
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)

                .build();

    }
}
