package com.renacer.renacer.app.fragrances.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.renacer.renacer.app.fragrances.models.FragranceModel;
import com.renacer.renacer.app.fragrances.models.FragranceModelInputDTO;
import com.renacer.renacer.app.fragrances.repository.FragranceRepository;
import com.renacer.renacer.util.cloudinary.CloudinaryService;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class FragranceServiceTest {

    @Mock
    private FragranceRepository fragranceRepository;

    @Mock
    private CloudinaryService cloudinary;

    @InjectMocks
    private FragranceService fragranceService;

    @BeforeEach
    void setUp() {
        when(fragranceRepository.save(any(FragranceModel.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private FragranceModelInputDTO dto(String intention) {
        FragranceModelInputDTO dto = new FragranceModelInputDTO();
        dto.setName("Aura Dulce");
        dto.setDescription("Vainilla y coco");
        dto.setIntention(intention);
        return dto;
    }

    @Test
    void saveFragrance_guardaIntencionRecortada() {
        FragranceModel saved = fragranceService.saveFragrance(dto("  Calma · para volver a vos  "), null);
        assertEquals("Calma · para volver a vos", saved.getIntention());
    }

    @Test
    void saveFragrance_intencionEnBlancoQuedaNull() {
        FragranceModel saved = fragranceService.saveFragrance(dto("   "), null);
        assertNull(saved.getIntention());
    }

    @Test
    void updateFragrance_borrarIntencion() {
        FragranceModel existing = new FragranceModel();
        existing.setId(1);
        existing.setName("Aura Dulce");
        existing.setDescription("Vainilla y coco");
        existing.setImage("https://res.cloudinary.com/x/aura.jpg");
        existing.setIntention("Calma");
        when(fragranceRepository.findById(1)).thenReturn(Optional.of(existing));

        FragranceModel updated = fragranceService.updateFragrance(1, dto(null), null);

        assertNull(updated.getIntention());
    }

    @Test
    void updateFragrance_sinImagenNoTocaCloudinary() {
        FragranceModel existing = new FragranceModel();
        existing.setId(1);
        existing.setName("Aura Dulce");
        existing.setDescription("Vainilla y coco");
        existing.setImage("https://res.cloudinary.com/x/aura.jpg");
        when(fragranceRepository.findById(1)).thenReturn(Optional.of(existing));

        FragranceModel updated = fragranceService.updateFragrance(1, dto("Calma"), null);

        assertEquals("Calma", updated.getIntention());
        verifyNoInteractions(cloudinary);
    }
}
