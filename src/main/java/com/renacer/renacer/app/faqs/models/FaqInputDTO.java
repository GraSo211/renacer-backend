package com.renacer.renacer.app.faqs.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class FaqInputDTO {

    @NotBlank(message = "section is required")
    @Size(max = 80)
    String section;

    @NotBlank(message = "question is required")
    @Size(max = 255)
    String question;

    @NotBlank(message = "answer is required")
    @Size(max = 5000)
    String answer;
}
