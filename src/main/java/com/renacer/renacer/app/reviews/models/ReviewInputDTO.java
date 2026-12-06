package com.renacer.renacer.app.reviews.models;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ReviewInputDTO {

    @Min(value = 1, message = "La puntuación va de 1 a 5.")
    @Max(value = 5, message = "La puntuación va de 1 a 5.")
    private int rating;

    @Size(max = 1000, message = "El comentario admite hasta 1000 caracteres.")
    private String comment;
}
