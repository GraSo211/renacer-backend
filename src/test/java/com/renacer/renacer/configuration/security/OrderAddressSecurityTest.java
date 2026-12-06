package com.renacer.renacer.configuration.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import com.renacer.renacer.app.address.controllers.AddressController;
import com.renacer.renacer.app.address.models.UserAddressModel;
import com.renacer.renacer.app.address.services.AddressService;
import com.renacer.renacer.app.orders.controllers.OrderController;
import com.renacer.renacer.app.orders.models.DTOs.OrderDTO;
import com.renacer.renacer.app.orders.models.OrderModel;
import com.renacer.renacer.app.orders.services.OrderService;
import com.renacer.renacer.app.users.models.UserModel;
import com.renacer.renacer.app.users.repository.UserRepository;

/**
 * Pedidos y direcciones: sin sesión no se puede nada, cada cliente solo ve y
 * toca lo suyo, y aprobar pedidos o listar todos es solo de administradores.
 */
@WebMvcTest(controllers = { OrderController.class, AddressController.class })
@Import({ SecurityConfig.class, CurrentUser.class })
class OrderAddressSecurityTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private OrderService orderService;

    @MockitoBean
    private AddressService addressService;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private AuthenticationProvider authenticationProvider;

    @MockitoBean
    private JwtUtils jwtUtils;

    private static final String CLIENTE_EMAIL = "cliente@mail.com";
    private final UserModel cliente = usuario();
    private final UserModel otro = usuario();
    private final UUID pedidoAjeno = UUID.randomUUID();
    private final UUID pedidoPropio = UUID.randomUUID();

    private static UserModel usuario() {
        UserModel u = new UserModel();
        u.setId(UUID.randomUUID());
        return u;
    }

    private static OrderModel pedidoDe(UserModel duenio) {
        OrderModel o = new OrderModel();
        o.setUser(duenio);
        return o;
    }

    @BeforeEach
    void datos() {
        when(userRepository.findByEmail(CLIENTE_EMAIL)).thenReturn(Optional.of(cliente));
        when(orderService.findOrderById(pedidoAjeno)).thenReturn(pedidoDe(otro));
        when(orderService.findOrderById(pedidoPropio)).thenReturn(pedidoDe(cliente));
    }

    private static RequestPostProcessor clienteLogueado() {
        return user(CLIENTE_EMAIL).authorities(() -> "USER");
    }

    private static RequestPostProcessor admin() {
        return user("admin@mail.com").authorities(() -> "ADMIN");
    }

    private int codigo(MockHttpServletRequestBuilder request) throws Exception {
        return mvc.perform(request).andReturn().getResponse().getStatus();
    }

    private void esperaRechazoSinSesion(MockHttpServletRequestBuilder request) throws Exception {
        int s = codigo(request);
        assertTrue(s == 401 || s == 403, "Se esperaba 401/403 sin sesión y fue " + s);
    }

    // --- Sin sesión ---

    @Test
    void sinSesionNoSePuedeAprobarPedido() throws Exception {
        esperaRechazoSinSesion(put("/api/orders/id/" + pedidoAjeno + "/controlled/true"));
    }

    @Test
    void sinSesionNoSePuedenVerPedidos() throws Exception {
        esperaRechazoSinSesion(get("/api/orders/"));
        esperaRechazoSinSesion(get("/api/orders/paginated"));
        esperaRechazoSinSesion(get("/api/orders/id/" + pedidoAjeno));
        esperaRechazoSinSesion(get("/api/orders/user/" + otro.getId()));
    }

    @Test
    void sinSesionNoSePuedeCrearPedido() throws Exception {
        esperaRechazoSinSesion(post("/api/orders/").contentType(MediaType.APPLICATION_JSON).content("{}"));
    }

    @Test
    void sinSesionNoSePuedenTocarDirecciones() throws Exception {
        esperaRechazoSinSesion(get("/api/address/"));
        esperaRechazoSinSesion(get("/api/address/user/" + otro.getId()));
        esperaRechazoSinSesion(post("/api/address/").contentType(MediaType.APPLICATION_JSON).content("{}"));
        esperaRechazoSinSesion(put("/api/address/" + otro.getId()).contentType(MediaType.APPLICATION_JSON).content("{}"));
        esperaRechazoSinSesion(delete("/api/address/user/" + otro.getId()));
    }

    // --- Cliente ---

    @Test
    void clienteNoPuedeAprobarPedido() throws Exception {
        mvc.perform(put("/api/orders/id/" + pedidoPropio + "/controlled/true").with(clienteLogueado()))
                .andExpect(status().isForbidden());
    }

    @Test
    void clienteNoPuedeListarTodosLosPedidos() throws Exception {
        mvc.perform(get("/api/orders/").with(clienteLogueado())).andExpect(status().isForbidden());
        mvc.perform(get("/api/orders/paginated").with(clienteLogueado())).andExpect(status().isForbidden());
        mvc.perform(get("/api/address/").with(clienteLogueado())).andExpect(status().isForbidden());
    }

    @Test
    void clienteNoPuedeVerPedidoAjeno() throws Exception {
        mvc.perform(get("/api/orders/id/" + pedidoAjeno).with(clienteLogueado())).andExpect(status().isForbidden());
        mvc.perform(get("/api/orders/user/" + otro.getId()).with(clienteLogueado())).andExpect(status().isForbidden());
    }

    @Test
    void clientePuedeVerSuPedido() throws Exception {
        mvc.perform(get("/api/orders/id/" + pedidoPropio).with(clienteLogueado())).andExpect(status().isOk());
        mvc.perform(get("/api/orders/user/" + cliente.getId()).with(clienteLogueado())).andExpect(status().isOk());
    }

    @Test
    void elPedidoQuedaANombreDeQuienLoHace() throws Exception {
        String cuerpo = "{\"user\":\"" + otro.getId() + "\",\"orderItems\":[]}";
        mvc.perform(post("/api/orders/").with(clienteLogueado())
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo));

        ArgumentCaptor<OrderDTO> dto = ArgumentCaptor.forClass(OrderDTO.class);
        verify(orderService).saveOrder(dto.capture());
        assertEquals(cliente.getId(), dto.getValue().getUser());
    }

    @Test
    void ignoraPreciosYTotalesQueMandeElCliente() throws Exception {
        // Un front desactualizado todavía manda precios: se ignoran (los calcula el backend) en vez de fallar.
        String cuerpo = "{\"subTotal\":1,\"tax\":0,\"total\":1,\"itemsInOrder\":1,"
                + "\"orderItems\":[{\"product\":\"" + UUID.randomUUID() + "\",\"quantity\":1,\"price\":1}]}";
        mvc.perform(post("/api/orders/").with(clienteLogueado())
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isCreated());
    }

    @Test
    void clienteNoPuedeTocarDireccionAjena() throws Exception {
        mvc.perform(get("/api/address/user/" + otro.getId()).with(clienteLogueado())).andExpect(status().isForbidden());
        mvc.perform(put("/api/address/" + otro.getId()).with(clienteLogueado())
                .contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isForbidden());
        mvc.perform(delete("/api/address/user/" + otro.getId()).with(clienteLogueado())).andExpect(status().isForbidden());
    }

    @Test
    void laDireccionSeGuardaParaQuienLaCrea() throws Exception {
        String cuerpo = "{\"nombre\":\"A\",\"user\":{\"id\":\"" + otro.getId() + "\"}}";
        mvc.perform(post("/api/address/").with(clienteLogueado())
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo));

        ArgumentCaptor<UserAddressModel> address = ArgumentCaptor.forClass(UserAddressModel.class);
        verify(addressService).saveAddress(address.capture());
        assertEquals(cliente.getId(), address.getValue().getUser().getId());
    }

    // --- Admin ---

    @Test
    void adminPuedeAprobarYVerCualquierPedido() throws Exception {
        when(orderService.updateOrderControlled(any(), any(Boolean.class))).thenReturn(pedidoDe(otro));
        int aprobar = codigo(put("/api/orders/id/" + pedidoAjeno + "/controlled/true").with(admin()));
        assertNotEquals(401, aprobar);
        assertNotEquals(403, aprobar);
        mvc.perform(get("/api/orders/id/" + pedidoAjeno).with(admin())).andExpect(status().isOk());
    }
}
