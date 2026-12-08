package com.renacer.renacer.configuration.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.renacer.renacer.app.reviews.controllers.ReviewController;
import com.renacer.renacer.app.reviews.services.ReviewService;
import com.renacer.renacer.app.users.models.UserModel;
import com.renacer.renacer.app.users.repository.UserRepository;

/** Reseñas: leerlas es público; escribir o borrar exige sesión. */
@WebMvcTest(controllers = ReviewController.class)
@Import({ SecurityConfig.class, CurrentUser.class })
class ReviewSecurityTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ReviewService reviewService;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private AuthenticationProvider authenticationProvider;

    @MockitoBean
    private JwtUtils jwtUtils;

    private static final String CLIENTE_EMAIL = "cliente@mail.com";
    private final UserModel cliente = new UserModel();
    private final UUID producto = UUID.randomUUID();

    @BeforeEach
    void datos() {
        cliente.setId(UUID.randomUUID());
        when(userRepository.findByEmail(CLIENTE_EMAIL)).thenReturn(Optional.of(cliente));
        when(reviewService.findByProduct(eq(producto), any())).thenReturn(Page.empty());
    }

    private int codigo(MockHttpServletRequestBuilder request) throws Exception {
        return mvc.perform(request).andReturn().getResponse().getStatus();
    }

    private void esperaRechazoSinSesion(MockHttpServletRequestBuilder request) throws Exception {
        int s = codigo(request);
        assertTrue(s == 401 || s == 403, "Se esperaba 401/403 sin sesión y fue " + s);
    }

    @Test
    void cualquieraLeeLasResenias() throws Exception {
        assertEquals(200, codigo(get("/api/reviews/product/" + producto)));
    }

    @Test
    void sinSesionNoSeEscribeNiSeBorra() throws Exception {
        esperaRechazoSinSesion(get("/api/reviews/product/" + producto + "/me"));
        esperaRechazoSinSesion(post("/api/reviews/product/" + producto)
                .contentType(MediaType.APPLICATION_JSON).content("{\"rating\":5}"));
        esperaRechazoSinSesion(delete("/api/reviews/" + UUID.randomUUID()));
    }

    @Test
    void clienteReseniaANombrePropio() throws Exception {
        int s = codigo(post("/api/reviews/product/" + producto)
                .with(user(CLIENTE_EMAIL).authorities(() -> "USER"))
                .contentType(MediaType.APPLICATION_JSON).content("{\"rating\":4,\"comment\":\"Linda\"}"));
        assertEquals(200, s);
        verify(reviewService).saveReview(eq(producto), any(), eq(cliente));
    }

    @Test
    void puntuacionFueraDeRangoEsRechazada() throws Exception {
        int s = codigo(post("/api/reviews/product/" + producto)
                .with(user(CLIENTE_EMAIL).authorities(() -> "USER"))
                .contentType(MediaType.APPLICATION_JSON).content("{\"rating\":7}"));
        assertEquals(400, s);
    }

    @Test
    void listadoDeModeracionSoloParaAdmin() throws Exception {
        esperaRechazoSinSesion(get("/api/reviews/admin"));
        assertEquals(403, codigo(get("/api/reviews/admin").with(user(CLIENTE_EMAIL).authorities(() -> "USER"))));
        assertEquals(200, codigo(get("/api/reviews/admin").with(user("admin@mail.com").authorities(() -> "ADMIN"))));
    }
}
