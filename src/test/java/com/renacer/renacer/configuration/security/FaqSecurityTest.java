package com.renacer.renacer.configuration.security;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import com.renacer.renacer.app.faqs.controllers.FaqController;
import com.renacer.renacer.app.faqs.services.FaqService;

/** Las preguntas frecuentes se leen sin sesión, pero solo un admin las modifica. */
@WebMvcTest(controllers = FaqController.class)
@Import(SecurityConfig.class)
class FaqSecurityTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private FaqService faqService;

    @MockitoBean
    private AuthenticationProvider authenticationProvider;

    @MockitoBean
    private JwtUtils jwtUtils;

    private static final String BODY = "{\"section\":\"Envíos\",\"question\":\"¿Llega?\",\"answer\":\"Sí\"}";

    private static RequestPostProcessor cliente() {
        return user("cliente@mail.com").authorities(() -> "USER");
    }

    private static RequestPostProcessor admin() {
        return user("admin@mail.com").authorities(() -> "ADMIN");
    }

    @Test
    void cualquieraPuedeLeerLasPreguntas() throws Exception {
        mvc.perform(get("/api/faqs/")).andExpect(status().isOk());
    }

    @Test
    void clienteNoPuedeCrear() throws Exception {
        mvc.perform(post("/api/faqs/").with(cliente()).contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isForbidden());
    }

    @Test
    void clienteNoPuedeEditar() throws Exception {
        mvc.perform(put("/api/faqs/1").with(cliente()).contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isForbidden());
    }

    @Test
    void clienteNoPuedeReordenar() throws Exception {
        mvc.perform(put("/api/faqs/order").with(cliente()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"ids\":[1]}")).andExpect(status().isForbidden());
    }

    @Test
    void clienteNoPuedeBorrar() throws Exception {
        mvc.perform(delete("/api/faqs/1").with(cliente())).andExpect(status().isForbidden());
    }

    @Test
    void adminPuedeCrearEditarReordenarYBorrar() throws Exception {
        mvc.perform(post("/api/faqs/").with(admin()).contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated());
        mvc.perform(put("/api/faqs/1").with(admin()).contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isOk());
        mvc.perform(put("/api/faqs/order").with(admin()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"ids\":[1]}")).andExpect(status().isOk());
        mvc.perform(delete("/api/faqs/1").with(admin())).andExpect(status().isNoContent());
    }

    @Test
    void preguntaSinRespuestaEsRechazada() throws Exception {
        mvc.perform(post("/api/faqs/").with(admin()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"section\":\"Envíos\",\"question\":\"¿Llega?\",\"answer\":\" \"}"))
                .andExpect(status().isBadRequest());
    }
}
