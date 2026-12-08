package com.renacer.renacer.app.coupons.controllers;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.renacer.renacer.app.coupons.models.CouponInputDTO;
import com.renacer.renacer.app.coupons.models.CouponModel;
import com.renacer.renacer.app.coupons.models.CouponValidationDTO;
import com.renacer.renacer.app.coupons.services.CouponService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/coupons")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;

    /** Cualquier usuario con sesión: dice cuánto descuenta el código, sin consumirlo. */
    @GetMapping("/validate/{code}")
    public ResponseEntity<CouponValidationDTO> validate(@PathVariable String code) {
        CouponModel coupon = couponService.validate(code);
        return ResponseEntity.ok(new CouponValidationDTO(coupon.getCode(), coupon.getPercent()));
    }

    @GetMapping("/")
    public ResponseEntity<Page<CouponModel>> list(
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(couponService.findAll(pageable));
    }

    @PostMapping("/")
    public ResponseEntity<CouponModel> create(@RequestBody CouponInputDTO input) {
        return new ResponseEntity<>(couponService.create(input), HttpStatus.CREATED);
    }

    @PutMapping("/{id}/active/{active}")
    public ResponseEntity<CouponModel> setActive(@PathVariable UUID id, @PathVariable boolean active) {
        return ResponseEntity.ok(couponService.setActive(id, active));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        couponService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
