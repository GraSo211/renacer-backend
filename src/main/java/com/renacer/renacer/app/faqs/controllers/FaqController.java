package com.renacer.renacer.app.faqs.controllers;

import java.util.List;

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

import com.renacer.renacer.app.faqs.models.FaqInputDTO;
import com.renacer.renacer.app.faqs.models.FaqModel;
import com.renacer.renacer.app.faqs.models.FaqOrderDTO;
import com.renacer.renacer.app.faqs.services.FaqService;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api/faqs")
@AllArgsConstructor
public class FaqController {

    private final FaqService faqService;

    @GetMapping("/")
    public ResponseEntity<List<FaqModel>> getAll() {
        return ResponseEntity.ok(faqService.findAll());
    }

    @PostMapping("/")
    public ResponseEntity<FaqModel> create(@Valid @RequestBody FaqInputDTO faq) {
        return new ResponseEntity<>(faqService.create(faq), HttpStatus.CREATED);
    }

    @PutMapping("/order")
    public ResponseEntity<List<FaqModel>> reorder(@Valid @RequestBody FaqOrderDTO order) {
        return ResponseEntity.ok(faqService.reorder(order.getIds()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FaqModel> update(@PathVariable Integer id, @Valid @RequestBody FaqInputDTO faq) {
        return ResponseEntity.ok(faqService.update(id, faq));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        faqService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
