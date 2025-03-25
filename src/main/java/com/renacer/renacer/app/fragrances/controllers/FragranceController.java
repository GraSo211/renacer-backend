package com.renacer.renacer.app.fragrances.controllers;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.renacer.renacer.app.fragrances.models.FragranceModel;
import com.renacer.renacer.app.fragrances.models.FragranceModelInputDTO;
import com.renacer.renacer.app.fragrances.services.FragranceService;
import com.renacer.renacer.app.products.models.ProductModel;
import com.renacer.renacer.app.products.models.ProductModelInputDTO;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api/fragrances")
@AllArgsConstructor
public class FragranceController {

    private final FragranceService fragranceService;

    @GetMapping("/")
    public ResponseEntity<Iterable<FragranceModel>> getAllFragrance() {
        Iterable<FragranceModel> fragrances = fragranceService.findAllFragrances();
        if (!fragrances.iterator().hasNext()) {
            return ResponseEntity.notFound().build();
        }
        return new ResponseEntity<>(fragrances, HttpStatus.OK);
    }

    @GetMapping("/paginated")
    public ResponseEntity<Iterable<FragranceModel>> getAllFragrancesPaginated(Pageable pageable) {
        return ResponseEntity.ok(fragranceService.findAllFragrancesPaginated(pageable));
    }

    @GetMapping("/id/{id}")
    public ResponseEntity<FragranceModel> getFragrance(@PathVariable Integer id) {
        FragranceModel fragranceModel = fragranceService.findByIdFragrance(id);
        return new ResponseEntity<>(fragranceModel, HttpStatus.OK);
    }

    @PostMapping("/")
    public ResponseEntity<FragranceModel> postFragrance(
            @RequestPart @Valid FragranceModelInputDTO fragranceModel, @RequestPart MultipartFile image) {
        FragranceModel fragranceModelSaved = fragranceService.saveFragrance(fragranceModel, image);
        return new ResponseEntity<>(fragranceModelSaved, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<FragranceModel> putFragrance(@PathVariable Integer id,
            @Valid @RequestPart FragranceModelInputDTO fragranceModel,
            @RequestPart(required = false) MultipartFile image) {

        FragranceModel updatedFragrance = fragranceService.updateFragrance(id, fragranceModel, image);
        if (updatedFragrance != null) {
            return ResponseEntity.ok(updatedFragrance);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteFragrance(@PathVariable Integer id) {
        fragranceService.deleteFragrance(id);
        return ResponseEntity.ok().build();
    }

}
