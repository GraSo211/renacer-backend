package com.renacer.renacer.app.fragrances.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class FragranceModelInputDTO {
    
    @NotBlank(message="name is required")
    @Size(min=2, max=100)
    String name;
    

    @NotBlank(message="description is required")
    String description;

    @Size(max = 120)
    String intention;
}
