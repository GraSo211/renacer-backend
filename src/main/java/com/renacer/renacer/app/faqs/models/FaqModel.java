package com.renacer.renacer.app.faqs.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

/**
 * Pregunta frecuente. La página las agrupa por sección, en el orden en que cada
 * sección aparece por primera vez al recorrerlas por posición.
 */
@Data
@Entity
@Table(name = "faqs")
public class FaqModel {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    Integer id;

    @Column(nullable = false, length = 80)
    String section;

    @Column(nullable = false, length = 255)
    String question;

    @Column(nullable = false, columnDefinition = "TEXT")
    String answer;

    @Column(nullable = false)
    Integer position;
}
