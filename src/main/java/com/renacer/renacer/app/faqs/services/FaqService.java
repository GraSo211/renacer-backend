package com.renacer.renacer.app.faqs.services;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.renacer.renacer.app.faqs.models.FaqInputDTO;
import com.renacer.renacer.app.faqs.models.FaqModel;
import com.renacer.renacer.app.faqs.repository.FaqRepository;
import com.renacer.renacer.error.exceptions.BadRequestException;
import com.renacer.renacer.error.exceptions.NotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FaqService {
    private final FaqRepository faqRepository;

    public List<FaqModel> findAll() {
        return faqRepository.findAllByOrderByPositionAscIdAsc();
    }

    public FaqModel findById(Integer id) {
        return faqRepository.findById(id).orElseThrow(() -> new NotFoundException("Faq", id.toString()));
    }

    /** Las preguntas nuevas van al final. */
    public FaqModel create(FaqInputDTO dto) {
        FaqModel faq = new FaqModel();
        apply(faq, dto);
        faq.setPosition(faqRepository.findMaxPosition() + 1);
        return faqRepository.save(faq);
    }

    public FaqModel update(Integer id, FaqInputDTO dto) {
        FaqModel faq = findById(id);
        apply(faq, dto);
        return faqRepository.save(faq);
    }

    public void delete(Integer id) {
        faqRepository.delete(findById(id));
    }

    /**
     * Reordena todas las preguntas. Exige la lista completa, sin repetidos ni ids
     * desconocidos, para que nunca queden dos con la misma posición.
     */
    @Transactional
    public List<FaqModel> reorder(List<Integer> ids) {
        List<FaqModel> all = faqRepository.findAllByOrderByPositionAscIdAsc();
        Set<Integer> unique = new HashSet<>(ids);
        Set<Integer> existing = all.stream().map(FaqModel::getId).collect(Collectors.toSet());
        if (unique.size() != ids.size() || !unique.equals(existing)) {
            throw new BadRequestException("El orden debe incluir cada pregunta exactamente una vez.");
        }

        Map<Integer, FaqModel> byId = all.stream().collect(Collectors.toMap(FaqModel::getId, Function.identity()));
        for (int i = 0; i < ids.size(); i++) {
            byId.get(ids.get(i)).setPosition(i);
        }
        faqRepository.saveAll(all);
        return faqRepository.findAllByOrderByPositionAscIdAsc();
    }

    private static void apply(FaqModel faq, FaqInputDTO dto) {
        faq.setSection(dto.getSection().trim());
        faq.setQuestion(dto.getQuestion().trim());
        faq.setAnswer(dto.getAnswer().trim());
    }
}
