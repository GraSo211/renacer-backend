package com.renacer.renacer.configuration.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.renacer.renacer.app.products.controllers.ProductController;
import com.renacer.renacer.app.products.models.ProductModel;
import com.renacer.renacer.app.products.services.ProductService;
import com.renacer.renacer.app.users.controllers.UserController;
import com.renacer.renacer.app.users.models.UserModel;
import com.renacer.renacer.app.users.repository.UserRepository;
import com.renacer.renacer.app.users.services.UserService;

/** Edición rápida de stock y activación de cuentas: solo para administradores. */
@WebMvcTest(controllers = { ProductController.class, UserController.class })
@Import({ SecurityConfig.class, CurrentUser.class })
class StockAndUserActiveSecurityTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ProductService productService;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private AuthenticationProvider authenticationProvider;

    @MockitoBean
    private JwtUtils jwtUtils;

    private static final String ADMIN_EMAIL = "admin@mail.com";
    private static final String CLIENTE_EMAIL = "cliente@mail.com";
    private final UUID id = UUID.randomUUID();

    @BeforeEach
    void datos() {
        UserModel admin = new UserModel();
        admin.setId(UUID.randomUUID());
        UserModel cliente = new UserModel();
        cliente.setId(UUID.randomUUID());
        when(userRepository.findByEmail(ADMIN_EMAIL)).thenReturn(Optional.of(admin));
        when(userRepository.findByEmail(CLIENTE_EMAIL)).thenReturn(Optional.of(cliente));
        when(productService.updateStock(any(), anyInt())).thenReturn(new ProductModel());
        when(userService.updateUserActive(any(), anyBoolean(), any())).thenReturn(new UserModel());
    }

    private int codigo(MockHttpServletRequestBuilder request) throws Exception {
        return mvc.perform(request).andReturn().getResponse().getStatus();
    }

    @Test
    void soloElAdminEditaElStock() throws Exception {
        String url = "/api/products/" + id + "/stock/5";
        int sinSesion = codigo(put(url));
        assertTrue(sinSesion == 401 || sinSesion == 403);
        assertEquals(403, codigo(put(url).with(user(CLIENTE_EMAIL).authorities(() -> "USER"))));
        assertEquals(200, codigo(put(url).with(user(ADMIN_EMAIL).authorities(() -> "ADMIN"))));
    }

    @Test
    void soloElAdminActivaOdesactivaCuentas() throws Exception {
        String url = "/api/users/" + id + "/active/false";
        int sinSesion = codigo(put(url));
        assertTrue(sinSesion == 401 || sinSesion == 403);
        assertEquals(403, codigo(put(url).with(user(CLIENTE_EMAIL).authorities(() -> "USER"))));
        assertEquals(200, codigo(put(url).with(user(ADMIN_EMAIL).authorities(() -> "ADMIN"))));
    }
}
