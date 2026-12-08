package com.renacer.renacer.app.coupons.services;

import java.time.Instant;
import java.util.UUID;
import java.util.regex.Pattern;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.renacer.renacer.app.coupons.models.CouponInputDTO;
import com.renacer.renacer.app.coupons.models.CouponModel;
import com.renacer.renacer.app.coupons.repository.CouponRepository;
import com.renacer.renacer.error.exceptions.BadRequestException;
import com.renacer.renacer.error.exceptions.NotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CouponService {

    static final int MAX_PERCENT = 90;
    private static final Pattern CODE = Pattern.compile("[A-Z0-9_-]{3,30}");
    private static final String INVALID = "El cupón no existe o ya no está vigente";

    private final CouponRepository couponRepository;

    public Page<CouponModel> findAll(Pageable pageable) {
        return couponRepository.findAllPaginated(pageable);
    }

    public static String normalize(String code) {
        return code == null ? "" : code.trim().toUpperCase();
    }

    /** Comprueba que el cupón se pueda usar ahora, sin consumirlo. Es lo que ve el cliente al ingresarlo. */
    public CouponModel validate(String code) {
        CouponModel coupon = couponRepository.findByCode(normalize(code))
                .orElseThrow(() -> new BadRequestException(INVALID));
        if (!isUsable(coupon, Instant.now())) {
            throw new BadRequestException(INVALID);
        }
        return coupon;
    }

    /** Consume un uso. Debe llamarse dentro de la transacción que crea el pedido. */
    @Transactional
    public CouponModel redeem(String code) {
        CouponModel coupon = couponRepository.findByCode(normalize(code))
                .orElseThrow(() -> new BadRequestException(INVALID));
        if (couponRepository.redeem(coupon.getId(), Instant.now()) == 0) {
            throw new BadRequestException(INVALID);
        }
        return coupon;
    }

    @Transactional
    public CouponModel create(CouponInputDTO input) {
        String code = normalize(input.getCode());
        if (!CODE.matcher(code).matches()) {
            throw new BadRequestException("El código debe tener de 3 a 30 letras, números, guiones o guiones bajos");
        }
        Integer percent = input.getPercent();
        if (percent == null || percent < 1 || percent > MAX_PERCENT) {
            throw new BadRequestException("El descuento debe ser de 1 a " + MAX_PERCENT + "%");
        }
        if (input.getMaxUses() != null && input.getMaxUses() < 1) {
            throw new BadRequestException("El tope de usos debe ser al menos 1");
        }
        if (input.getExpiresAt() != null && !input.getExpiresAt().isAfter(Instant.now())) {
            throw new BadRequestException("La fecha de vencimiento ya pasó");
        }
        if (couponRepository.findByCode(code).isPresent()) {
            throw new BadRequestException("Ya existe un cupón con ese código");
        }

        CouponModel coupon = new CouponModel();
        coupon.setCode(code);
        coupon.setPercent(percent);
        coupon.setExpiresAt(input.getExpiresAt());
        coupon.setMaxUses(input.getMaxUses());
        return couponRepository.save(coupon);
    }

    public CouponModel setActive(UUID id, boolean active) {
        CouponModel coupon = find(id);
        coupon.setActive(active);
        return couponRepository.save(coupon);
    }

    /** Los pedidos ya hechos guardan el código y el porcentaje, así que borrar no los afecta. */
    public void delete(UUID id) {
        couponRepository.delete(find(id));
    }

    private CouponModel find(UUID id) {
        return couponRepository.findById(id).orElseThrow(() -> new NotFoundException("Coupon", id.toString()));
    }

    static boolean isUsable(CouponModel coupon, Instant now) {
        return coupon.isActive()
                && (coupon.getExpiresAt() == null || coupon.getExpiresAt().isAfter(now))
                && (coupon.getMaxUses() == null || coupon.getUsedCount() < coupon.getMaxUses());
    }
}
