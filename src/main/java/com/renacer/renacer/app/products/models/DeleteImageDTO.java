package com.renacer.renacer.app.products.models;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DeleteImageDTO {
    @NotNull
    String url;
}
