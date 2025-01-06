package com.renacer.renacer.configuration.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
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
    private final CustomOAuth2UserService handlerOauthUser;
    private final CustomAuthenticationSuccessHandler successHandler;

    @Bean
    @Order(0)
    public SecurityFilterChain securityFilterChainPublic(HttpSecurity httpSecurity) throws Exception {

        return httpSecurity
                .csrf(csrf -> csrf.disable())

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
                    request.requestMatchers(HttpMethod.POST, "/api/products/").authenticated();
                    request.requestMatchers(HttpMethod.PUT, "/api/products/*").hasRole("ADMIN");
                    request.requestMatchers(HttpMethod.DELETE, "/api/products/*").hasRole("ADMIN");

                    // USERS
                    request.requestMatchers(HttpMethod.GET, "/api/users/").hasRole("ADMIN");
                    request.requestMatchers(HttpMethod.GET, "/api/users/*").hasRole("ADMIN");
                    request.requestMatchers(HttpMethod.PUT, "/api/users/**").authenticated();

                    // Denegar cualquier otra solicitud no configurada
                    request.anyRequest().denyAll();
                })

                .oauth2Login(oauth2LoginCustomizer -> oauth2LoginCustomizer
                        .userInfoEndpoint(userInfoEndpoint -> userInfoEndpoint
                                .userService(handlerOauthUser))
                        .successHandler(successHandler))

                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationProvider(authenticationProvider)
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)

                .build();

    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration)
            throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

}