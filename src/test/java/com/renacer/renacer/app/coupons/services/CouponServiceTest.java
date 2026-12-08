package com.renacer.renacer.app.coupons.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.renacer.renacer.app.coupons.models.CouponInputDTO;
import com.renacer.renacer.app.coupons.models.CouponModel;
import com.renacer.renacer.app.coupons.repository.CouponRepository;
import com.renacer.renacer.error.exceptions.BadRequestException;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CouponServiceTest {

    @Mock
    private CouponRepository couponRepository;

    @InjectMocks
    private CouponService couponService;

    @BeforeEach
    void setUp() {
        when(couponRepository.save(any(CouponModel.class))).thenAnswer(i -> i.getArgument(0));
    }

    private static CouponInputDTO input(String code, Integer percent) {
        CouponInputDTO dto = new CouponInputDTO();
        dto.setCode(code);
        dto.setPercent(percent);
        return dto;
    }

    private static CouponModel coupon(String code) {
        CouponModel c = new CouponModel();
        c.setId(UUID.randomUUID());
        c.setCode(code);
        c.setPercent(10);
        return c;
    }

    @Test
    void creaElCuponConElCodigoNormalizado() {
        CouponModel created = couponService.create(input("  verano-10 ", 10));
        assertEquals("VERANO-10", created.getCode());
        assertEquals(10, created.getPercent());
        assertTrue(created.isActive());
    }

    @Test
    void rechazaCodigosYPorcentajesInvalidos() {
        assertThrows(BadRequestException.class, () -> couponService.create(input("ab", 10)));
        assertThrows(BadRequestException.class, () -> couponService.create(input("CON ESPACIO", 10)));
        assertThrows(BadRequestException.class, () -> couponService.create(input("VALIDO", 0)));
        assertThrows(BadRequestException.class, () -> couponService.create(input("VALIDO", 91)));
        assertThrows(BadRequestException.class, () -> couponService.create(input("VALIDO", null)));
        verify(couponRepository, never()).save(any());
    }

    @Test
    void rechazaCodigoRepetidoTopeInvalidoYVencimientoPasado() {
        when(couponRepository.findByCode("REPE")).thenReturn(Optional.of(coupon("REPE")));
        assertThrows(BadRequestException.class, () -> couponService.create(input("repe", 10)));

        CouponInputDTO sinUsos = input("NUEVO", 10);
        sinUsos.setMaxUses(0);
        assertThrows(BadRequestException.class, () -> couponService.create(sinUsos));

        CouponInputDTO vencido = input("NUEVO", 10);
        vencido.setExpiresAt(Instant.now().minus(1, ChronoUnit.DAYS));
        assertThrows(BadRequestException.class, () -> couponService.create(vencido));
    }

    @Test
    void validaSoloCuponesVigentes() {
        CouponModel vigente = coupon("OK");
        CouponModel inactivo = coupon("OFF");
        inactivo.setActive(false);
        CouponModel vencido = coupon("VIEJO");
        vencido.setExpiresAt(Instant.now().minus(1, ChronoUnit.HOURS));
        CouponModel agotado = coupon("AGOTADO");
        agotado.setMaxUses(5);
        agotado.setUsedCount(5);
        for (CouponModel c : new CouponModel[] { vigente, inactivo, vencido, agotado }) {
            when(couponRepository.findByCode(c.getCode())).thenReturn(Optional.of(c));
        }

        assertEquals("OK", couponService.validate(" ok ").getCode());
        assertThrows(BadRequestException.class, () -> couponService.validate("OFF"));
        assertThrows(BadRequestException.class, () -> couponService.validate("VIEJO"));
        assertThrows(BadRequestException.class, () -> couponService.validate("AGOTADO"));
        assertThrows(BadRequestException.class, () -> couponService.validate("NOEXISTE"));
    }

    @Test
    void canjearFallaSiLaBaseYaNoLoDejaUsar() {
        CouponModel c = coupon("ULTIMO");
        when(couponRepository.findByCode("ULTIMO")).thenReturn(Optional.of(c));

        when(couponRepository.redeem(any(), any())).thenReturn(1);
        assertEquals("ULTIMO", couponService.redeem("ultimo").getCode());

        when(couponRepository.redeem(any(), any())).thenReturn(0);
        assertThrows(BadRequestException.class, () -> couponService.redeem("ULTIMO"));
    }

    @Test
    void usabilidadRespetaTopeYVencimiento() {
        CouponModel c = coupon("X");
        c.setMaxUses(2);
        c.setUsedCount(1);
        assertTrue(CouponService.isUsable(c, Instant.now()));
        c.setUsedCount(2);
        assertFalse(CouponService.isUsable(c, Instant.now()));
    }
}
