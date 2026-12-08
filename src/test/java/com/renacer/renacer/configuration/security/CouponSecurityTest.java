package com.renacer.renacer.configuration.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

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

import com.renacer.renacer.app.coupons.controllers.CouponController;
import com.renacer.renacer.app.coupons.models.CouponModel;
import com.renacer.renacer.app.coupons.services.CouponService;
import com.renacer.renacer.app.users.repository.UserRepository;

/** Cupones: cualquier usuario con sesión comprueba un código; todo lo demás es del administrador. */
@WebMvcTest(controllers = CouponController.class)
@Import({ SecurityConfig.class, CurrentUser.class })
class CouponSecurityTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private CouponService couponService;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private AuthenticationProvider authenticationProvider;

    @MockitoBean
    private JwtUtils jwtUtils;

    private final UUID id = UUID.randomUUID();

    @BeforeEach
    void datos() {
        CouponModel coupon = new CouponModel();
        coupon.setCode("PROMO");
        coupon.setPercent(10);
        when(couponService.validate(any())).thenReturn(coupon);
        when(couponService.findAll(any())).thenReturn(Page.empty());
        when(couponService.create(any())).thenReturn(coupon);
        when(couponService.setActive(any(), org.mockito.ArgumentMatchers.anyBoolean())).thenReturn(coupon);
    }

    private int codigo(MockHttpServletRequestBuilder request) throws Exception {
        return mvc.perform(request).andReturn().getResponse().getStatus();
    }

    private static MockHttpServletRequestBuilder asUser(MockHttpServletRequestBuilder r) {
        return r.with(user("cliente@mail.com").authorities(() -> "USER"));
    }

    private static MockHttpServletRequestBuilder asAdmin(MockHttpServletRequestBuilder r) {
        return r.with(user("admin@mail.com").authorities(() -> "ADMIN"));
    }

    private void sinSesionRechazado(MockHttpServletRequestBuilder r) throws Exception {
        int s = codigo(r);
        assertTrue(s == 401 || s == 403, "Se esperaba 401/403 y fue " + s);
    }

    @Test
    void validarExigeSesionPeroNoAdmin() throws Exception {
        sinSesionRechazado(get("/api/coupons/validate/PROMO"));
        assertEquals(200, codigo(asUser(get("/api/coupons/validate/PROMO"))));
    }

    @Test
    void gestionarCuponesEsSoloDelAdmin() throws Exception {
        String body = "{\"code\":\"PROMO\",\"percent\":10}";
        sinSesionRechazado(get("/api/coupons/"));
        assertEquals(403, codigo(asUser(get("/api/coupons/"))));
        assertEquals(403, codigo(asUser(post("/api/coupons/").contentType(MediaType.APPLICATION_JSON).content(body))));
        assertEquals(403, codigo(asUser(put("/api/coupons/" + id + "/active/false"))));
        assertEquals(403, codigo(asUser(delete("/api/coupons/" + id))));

        assertEquals(200, codigo(asAdmin(get("/api/coupons/"))));
        assertEquals(201, codigo(asAdmin(post("/api/coupons/").contentType(MediaType.APPLICATION_JSON).content(body))));
        assertEquals(200, codigo(asAdmin(put("/api/coupons/" + id + "/active/false"))));
        assertEquals(204, codigo(asAdmin(delete("/api/coupons/" + id))));
    }
}
