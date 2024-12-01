package com.renacer.renacer.fragrances.controllers;

import java.lang.reflect.Array;
import java.security.InvalidParameterException;
import java.util.Optional;

import org.hibernate.engine.jdbc.env.internal.LobCreationLogging_.logger;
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

import com.renacer.renacer.fragrances.models.FragranceModel;
import com.renacer.renacer.fragrances.services.FragranceService;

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
        if(!fragrances.iterator().hasNext() ){
            return ResponseEntity.notFound().build();
        }
        return new ResponseEntity<>(fragrances, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FragranceModel> getFragrance(@PathVariable Integer id) {
        Optional<FragranceModel> fragranceModel = fragranceService.findByIdFragrance(id);
        if (!fragranceModel.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        return new ResponseEntity<>(fragranceModel.get(), HttpStatus.OK);
    }

    @PostMapping("/")
    public ResponseEntity<FragranceModel> postFragrance(@RequestBody @Valid FragranceModel fragranceModel) {
        FragranceModel fragranceModelSaved = fragranceService.saveFragrance(fragranceModel);
        return new ResponseEntity<>(fragranceModelSaved, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<FragranceModel> putFragrance(@PathVariable Integer id,
            @RequestBody FragranceModel fragranceModel) {
        FragranceModel fragranceModelUpdated = fragranceService.updateFragrance(id, fragranceModel);
        return new ResponseEntity<>(fragranceModelUpdated, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteFragrance(@PathVariable Integer id) {
        fragranceService.deleteFragrance(id);
        return ResponseEntity.ok().build();
    }

}
