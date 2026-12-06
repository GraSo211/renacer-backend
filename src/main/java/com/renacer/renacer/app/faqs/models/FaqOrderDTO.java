package com.renacer.renacer.app.faqs.models;

import java.util.List;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** Nuevo orden completo: los ids de todas las preguntas, de la primera a la última. */
@Data
public class FaqOrderDTO {

    @NotNull(message = "ids is required")
    List<Integer> ids;
}
