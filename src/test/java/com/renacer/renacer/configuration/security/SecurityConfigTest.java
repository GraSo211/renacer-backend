package com.renacer.renacer.configuration.security;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import com.renacer.renacer.app.fragrances.controllers.FragranceController;
import com.renacer.renacer.app.fragrances.services.FragranceService;
import com.renacer.renacer.app.products.controllers.ProductController;
import com.renacer.renacer.app.products.services.ProductService;

/**
 * Las rutas que modifican aromas y productos (incluidas las que llevan id)
 * solo las puede usar un administrador.
 */
@WebMvcTest(controllers = { FragranceController.class, ProductController.class })
@Import(SecurityConfig.class)
class SecurityConfigTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private FragranceService fragranceService;

    @MockitoBean
    private ProductService productService;

    @MockitoBean
    private AuthenticationProvider authenticationProvider;

    @MockitoBean
    private JwtUtils jwtUtils;

    private static final String PRODUCT_ID = UUID.randomUUID().toString();

    private static RequestPostProcessor cliente() {
        return user("cliente@mail.com").authorities(() -> "USER");
    }

    private static RequestPostProcessor admin() {
        return user("admin@mail.com").authorities(() -> "ADMIN");
    }

    private void esperaProhibido(MockHttpServletRequestBuilder request) throws Exception {
        mvc.perform(request.with(cliente())).andExpect(status().isForbidden());
    }

    @Test
    void clienteNoPuedeEditarAroma() throws Exception {
        esperaProhibido(put("/api/fragrances/1"));
    }

    @Test
    void clienteNoPuedeBorrarAroma() throws Exception {
        esperaProhibido(delete("/api/fragrances/1"));
    }

    @Test
    void clienteNoPuedeCrearAroma() throws Exception {
        esperaProhibido(post("/api/fragrances/"));
    }

    @Test
    void clienteNoPuedeEditarProducto() throws Exception {
        esperaProhibido(put("/api/products/" + PRODUCT_ID));
    }

    @Test
    void clienteNoPuedeBorrarImagenDeProducto() throws Exception {
        esperaProhibido(put("/api/products/" + PRODUCT_ID + "/delete-img"));
    }

    @Test
    void clienteNoPuedeBorrarProducto() throws Exception {
        esperaProhibido(delete("/api/products/" + PRODUCT_ID));
    }

    @Test
    void clienteNoPuedeCrearProducto() throws Exception {
        esperaProhibido(post("/api/products/"));
    }

    @Test
    void adminPuedeBorrarAroma() throws Exception {
        int status = mvc.perform(delete("/api/fragrances/1").with(admin())).andReturn().getResponse().getStatus();
        assertNotEquals(403, status);
        assertNotEquals(401, status);
    }

    @Test
    void adminPuedeBorrarProducto() throws Exception {
        int status = mvc.perform(delete("/api/products/" + PRODUCT_ID).with(admin())).andReturn().getResponse().getStatus();
        assertNotEquals(403, status);
        assertNotEquals(401, status);
    }

    @Test
    void cualquieraPuedeVerAromasYProductos() throws Exception {
        int aromas = mvc.perform(get("/api/fragrances/1")).andReturn().getResponse().getStatus();
        int productos = mvc.perform(get("/api/products/featured")).andReturn().getResponse().getStatus();
        assertNotEquals(401, aromas);
        assertNotEquals(403, aromas);
        assertNotEquals(401, productos);
        assertNotEquals(403, productos);
    }
}
