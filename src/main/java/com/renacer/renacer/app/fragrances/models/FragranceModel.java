package com.renacer.renacer.app.fragrances.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Entity
@Table(name = "fragrances")
public class FragranceModel {
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Id Integer id;

    @NotBlank(message="name is required")
    @Size(min=2, max=100)
    String name;
    

    @NotBlank(message="description is required")
    String description;
    
    
    @NotBlank(message="image is required")
    @Size(min=2, max=500)
    String image;

    @Size(max = 120)
    @Column(length = 120)
    String intention;
    

}
