package com.renacer.renacer.fragrances.controllers;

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

import com.renacer.renacer.fragrances.models.FragranceModelInputDTO;
import com.renacer.renacer.fragrances.models.FragranceModelOutputDTO;
import com.renacer.renacer.fragrances.services.FragranceService;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api/fragrances")
@AllArgsConstructor
public class FragranceController {

    private final FragranceService fragranceService;

    @GetMapping("/")
    public ResponseEntity<Iterable<FragranceModelOutputDTO>> getAllFragrance() {
        Iterable<FragranceModelOutputDTO> fragrances = fragranceService.findAllFragrances();
        if(!fragrances.iterator().hasNext() ){
            return ResponseEntity.notFound().build();
        }
        return new ResponseEntity<>(fragrances, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FragranceModelOutputDTO> getFragrance(@PathVariable Integer id) {
        FragranceModelOutputDTO fragranceModel = fragranceService.findByIdFragrance(id);
        return new ResponseEntity<>(fragranceModel, HttpStatus.OK);
    }

    @PostMapping("/")
    public ResponseEntity<FragranceModelOutputDTO> postFragrance(@RequestPart @Valid FragranceModelInputDTO fragranceModel, @RequestPart MultipartFile image) {
        FragranceModelOutputDTO fragranceModelSaved = fragranceService.saveFragrance(fragranceModel, image);
        return new ResponseEntity<>(fragranceModelSaved, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<FragranceModelOutputDTO> putFragrance(@PathVariable Integer id, @RequestBody @Valid FragranceModelOutputDTO fragranceModelOutputDTO) {
        FragranceModelOutputDTO fragranceModelUpdated = fragranceService.updateFragrance(id, fragranceModelOutputDTO);
        return new ResponseEntity<>(fragranceModelUpdated, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteFragrance(@PathVariable Integer id) {
        fragranceService.deleteFragrance(id);
        return ResponseEntity.ok().build();
    }

}
