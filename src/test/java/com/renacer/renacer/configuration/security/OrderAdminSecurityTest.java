package com.renacer.renacer.configuration.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import java.util.List;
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

import com.renacer.renacer.app.orders.controllers.OrderController;
import com.renacer.renacer.app.orders.models.OrderModel;
import com.renacer.renacer.app.orders.services.OrderService;
import com.renacer.renacer.app.users.models.UserModel;
import com.renacer.renacer.app.users.repository.UserRepository;

/** Pedidos: el listado filtrado es solo del admin; los comprobantes, del dueño o del admin. */
@WebMvcTest(controllers = OrderController.class)
@Import({ SecurityConfig.class, CurrentUser.class })
class OrderAdminSecurityTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private OrderService orderService;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private AuthenticationProvider authenticationProvider;

    @MockitoBean
    private JwtUtils jwtUtils;

    private static final String DUENIO_EMAIL = "duenio@mail.com";
    private static final String OTRO_EMAIL = "otro@mail.com";
    private static final String ADMIN_EMAIL = "admin@mail.com";
    private final UUID pedidoId = UUID.randomUUID();

    @BeforeEach
    void datos() {
        UserModel duenio = new UserModel();
        duenio.setId(UUID.randomUUID());
        UserModel otro = new UserModel();
        otro.setId(UUID.randomUUID());
        UserModel admin = new UserModel();
        admin.setId(UUID.randomUUID());
        when(userRepository.findByEmail(DUENIO_EMAIL)).thenReturn(Optional.of(duenio));
        when(userRepository.findByEmail(OTRO_EMAIL)).thenReturn(Optional.of(otro));
        when(userRepository.findByEmail(ADMIN_EMAIL)).thenReturn(Optional.of(admin));

        OrderModel pedido = new OrderModel();
        pedido.setId(pedidoId);
        pedido.setUser(duenio);
        when(orderService.findOrderById(pedidoId)).thenReturn(pedido);
        when(orderService.findProofsOfPayment(pedidoId)).thenReturn(List.of());
        when(orderService.searchOrders(any(), any(), any())).thenReturn(List.of());
    }

    private int codigo(MockHttpServletRequestBuilder request) throws Exception {
        return mvc.perform(request).andReturn().getResponse().getStatus();
    }

    @Test
    void listadoFiltradoSoloParaAdmin() throws Exception {
        int sinSesion = codigo(get("/api/orders/paginated?status=PENDING&q=ana"));
        assertTrue(sinSesion == 401 || sinSesion == 403);
        assertEquals(403, codigo(get("/api/orders/paginated").with(user(DUENIO_EMAIL).authorities(() -> "USER"))));
        assertEquals(200, codigo(get("/api/orders/paginated?status=SETTLED").with(user(ADMIN_EMAIL).authorities(() -> "ADMIN"))));
    }

    @Test
    void comprobantesSoloParaElDuenioOElAdmin() throws Exception {
        String url = "/api/orders/id/" + pedidoId + "/comprobantes";
        int sinSesion = codigo(get(url));
        assertTrue(sinSesion == 401 || sinSesion == 403);
        assertEquals(403, codigo(get(url).with(user(OTRO_EMAIL).authorities(() -> "USER"))));
        assertEquals(200, codigo(get(url).with(user(DUENIO_EMAIL).authorities(() -> "USER"))));
        assertEquals(200, codigo(get(url).with(user(ADMIN_EMAIL).authorities(() -> "ADMIN"))));
    }

    @Test
    void soloElAdminCambiaElEstadoDelPedido() throws Exception {
        String url = "/api/orders/id/" + pedidoId + "/status/SHIPPED";
        int sinSesion = codigo(put(url));
        assertTrue(sinSesion == 401 || sinSesion == 403);
        assertEquals(403, codigo(put(url).with(user(DUENIO_EMAIL).authorities(() -> "USER"))));
        assertEquals(200, codigo(put(url).with(user(ADMIN_EMAIL).authorities(() -> "ADMIN"))));
    }

    @Test
    void estadoDesconocidoEsRechazado() throws Exception {
        String url = "/api/orders/id/" + pedidoId + "/status/INVENTADO";
        assertEquals(400, codigo(put(url).with(user(ADMIN_EMAIL).authorities(() -> "ADMIN"))));
    }
}
