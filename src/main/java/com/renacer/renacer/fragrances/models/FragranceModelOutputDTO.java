package com.renacer.renacer.fragrances.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class FragranceModelOutputDTO {
    @NotBlank(message = "name is required")
    @Size(min = 2, max = 100)
    String name;

    @NotBlank(message = "description is required")
    String description;

    @NotBlank(message = "image is required")
    @Size(min = 2, max = 500)
    String image;

}
