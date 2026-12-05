package com.renacer.renacer.configuration.security;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.renacer.renacer.app.users.controllers.UserController;
import com.renacer.renacer.app.users.models.UserModel;
import com.renacer.renacer.app.users.models.UserModelSafeData;
import com.renacer.renacer.app.users.repository.UserRepository;
import com.renacer.renacer.app.users.services.UserService;

/**
 * Un usuario logueado solo puede consultar sus propios datos; los listados son
 * de admin; un token inválido responde 401; el hash de la contraseña nunca sale.
 */
@WebMvcTest(controllers = UserController.class)
@Import({ SecurityConfig.class, CurrentUser.class })
class UserAndTokenSecurityTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private AuthenticationProvider authenticationProvider;

    @MockitoBean
    private JwtUtils jwtUtils;

    private static final String CLIENTE_EMAIL = "cliente@mail.com";
    private final UserModel cliente = new UserModel();

    @BeforeEach
    void datos() {
        cliente.setId(UUID.randomUUID());
        cliente.setEmail(CLIENTE_EMAIL);
        cliente.setUsername("cliente");
        cliente.setPassword("$2a$10$hashsecreto");
        when(userRepository.findByEmail(CLIENTE_EMAIL)).thenReturn(Optional.of(cliente));
        when(userService.findUserByEmail(CLIENTE_EMAIL)).thenReturn(new UserModelSafeData());
        when(userService.findUserByUsername("cliente")).thenReturn(cliente);
    }

    private static RequestPostProcessor clienteLogueado() {
        return user(CLIENTE_EMAIL).authorities(() -> "USER");
    }

    private static RequestPostProcessor admin() {
        return user("admin@mail.com").authorities(() -> "ADMIN");
    }

    @Test
    void clienteNoPuedeVerDatosDeOtroUsuario() throws Exception {
        mvc.perform(get("/api/users/email/otro@mail.com").with(clienteLogueado())).andExpect(status().isForbidden());
        mvc.perform(get("/api/users/user/otro").with(clienteLogueado())).andExpect(status().isForbidden());
        verifyNoInteractions(userService);
    }

    @Test
    void clientePuedeVerSusDatos() throws Exception {
        mvc.perform(get("/api/users/email/" + CLIENTE_EMAIL).with(clienteLogueado())).andExpect(status().isOk());
        mvc.perform(get("/api/users/user/cliente").with(clienteLogueado())).andExpect(status().isOk());
    }

    @Test
    void clienteNoPuedeListarUsuarios() throws Exception {
        mvc.perform(get("/api/users/").with(clienteLogueado())).andExpect(status().isForbidden());
        mvc.perform(get("/api/users/paginated").with(clienteLogueado())).andExpect(status().isForbidden());
    }

    @Test
    void adminPuedeVerCualquierUsuario() throws Exception {
        when(userService.findUserByEmail("otro@mail.com")).thenReturn(new UserModelSafeData());
        mvc.perform(get("/api/users/email/otro@mail.com").with(admin())).andExpect(status().isOk());
    }

    @Test
    void laRespuestaNoIncluyeElHashDeLaContrasena() throws Exception {
        mvc.perform(get("/api/users/user/cliente").with(clienteLogueado()))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("hashsecreto"))))
                .andExpect(content().string(not(containsString("password"))));
    }

    @Test
    void tokenInvalidoDevuelve401() throws Exception {
        when(jwtUtils.validateToken(anyString())).thenThrow(new JWTVerificationException("Token invalid"));
        mvc.perform(get("/api/users/email/" + CLIENTE_EMAIL).header(HttpHeaders.AUTHORIZATION, "Bearer basura"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string(containsString("Token inválido o vencido.")));
    }

    @Test
    void cabeceraMalFormadaDevuelve401() throws Exception {
        mvc.perform(get("/api/users/email/" + CLIENTE_EMAIL).header(HttpHeaders.AUTHORIZATION, "abc"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/users/email/" + CLIENTE_EMAIL).header(HttpHeaders.AUTHORIZATION, "Bearer "))
                .andExpect(status().isUnauthorized());
    }
}
