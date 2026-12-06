package com.renacer.renacer.app.faqs.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.renacer.renacer.app.faqs.models.FaqInputDTO;
import com.renacer.renacer.app.faqs.models.FaqModel;
import com.renacer.renacer.app.faqs.repository.FaqRepository;
import com.renacer.renacer.error.exceptions.BadRequestException;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class FaqServiceTest {

    @Mock
    private FaqRepository faqRepository;

    @InjectMocks
    private FaqService faqService;

    private List<FaqModel> stored;

    @BeforeEach
    void setUp() {
        stored = new ArrayList<>(List.of(faq(1, 0), faq(2, 1), faq(3, 2)));
        when(faqRepository.findAllByOrderByPositionAscIdAsc()).thenAnswer(inv -> {
            List<FaqModel> sorted = new ArrayList<>(stored);
            sorted.sort((a, b) -> a.getPosition() - b.getPosition());
            return sorted;
        });
        when(faqRepository.save(any(FaqModel.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private static FaqModel faq(int id, int position) {
        FaqModel f = new FaqModel();
        f.setId(id);
        f.setSection("Envíos");
        f.setQuestion("Pregunta " + id);
        f.setAnswer("Respuesta " + id);
        f.setPosition(position);
        return f;
    }

    private static FaqInputDTO dto(String section, String question, String answer) {
        FaqInputDTO dto = new FaqInputDTO();
        dto.setSection(section);
        dto.setQuestion(question);
        dto.setAnswer(answer);
        return dto;
    }

    @Test
    void create_vaAlFinalYRecortaEspacios() {
        when(faqRepository.findMaxPosition()).thenReturn(2);
        FaqModel saved = faqService.create(dto("  Envíos ", " ¿Llega rápido? ", " Sí. "));
        assertEquals(3, saved.getPosition());
        assertEquals("Envíos", saved.getSection());
        assertEquals("¿Llega rápido?", saved.getQuestion());
        assertEquals("Sí.", saved.getAnswer());
    }

    @Test
    void create_primeraPreguntaQuedaEnCero() {
        when(faqRepository.findMaxPosition()).thenReturn(-1);
        assertEquals(0, faqService.create(dto("A", "B", "C")).getPosition());
    }

    @Test
    void reorder_asignaPosicionesSegunLaLista() {
        List<FaqModel> result = faqService.reorder(List.of(3, 1, 2));
        assertEquals(List.of(3, 1, 2), result.stream().map(FaqModel::getId).toList());
        assertEquals(List.of(0, 1, 2), result.stream().map(FaqModel::getPosition).toList());
    }

    @Test
    void reorder_rechazaListaIncompleta() {
        assertThrows(BadRequestException.class, () -> faqService.reorder(List.of(3, 1)));
        verify(faqRepository, never()).saveAll(anyList());
    }

    @Test
    void reorder_rechazaRepetidos() {
        assertThrows(BadRequestException.class, () -> faqService.reorder(List.of(1, 1, 2, 3)));
    }

    @Test
    void reorder_rechazaIdsDesconocidos() {
        assertThrows(BadRequestException.class, () -> faqService.reorder(List.of(1, 2, 99)));
    }

    @Test
    void seeder_cargaPreguntasConPosicionesConsecutivas() {
        List<FaqModel> defaults = FaqSeeder.defaults();
        for (int i = 0; i < defaults.size(); i++) {
            assertEquals(i, defaults.get(i).getPosition());
        }
    }
}
