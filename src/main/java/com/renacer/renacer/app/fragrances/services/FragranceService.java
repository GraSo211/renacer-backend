package com.renacer.renacer.app.fragrances.services;

import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.renacer.renacer.error.exceptions.NotFoundException;
import com.renacer.renacer.app.fragrances.models.FragranceModel;
import com.renacer.renacer.app.fragrances.models.FragranceModelInputDTO;
import com.renacer.renacer.app.fragrances.repository.FragranceRepository;
import com.renacer.renacer.util.CloudinaryService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FragranceService {
    private final FragranceRepository fragranceRepository;
    private final CloudinaryService cloudinaryService;

    public Iterable<FragranceModel> findAllFragrances() {
        Iterable<FragranceModel> fragrancesModel = fragranceRepository.findAll();
        return fragrancesModel;
    }

    public FragranceModel findByIdFragrance(Integer id) {
        return fragranceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Fragrance", id.toString()));
    }

    public FragranceModel saveFragrance(FragranceModelInputDTO fragranceModelInputDTO, MultipartFile image) {
        String url = cloudinaryService.uploadFile(image);
        FragranceModel FragranceModel = new FragranceModel();
        FragranceModel.setName(fragranceModelInputDTO.getName());
        FragranceModel.setDescription(fragranceModelInputDTO.getDescription());
        FragranceModel.setImage(url);
        return fragranceRepository.save(FragranceModel);
    }

    public FragranceModel updateFragrance(Integer id, FragranceModel FragranceModel) {
        Optional<FragranceModel> fragranceModelFinded = fragranceRepository.findById(id);
        if (fragranceModelFinded.isPresent()) {
            FragranceModel fragranceModelToUpdate = fragranceModelFinded.get();
            fragranceModelToUpdate.setName(FragranceModel.getName());
            fragranceModelToUpdate.setDescription(FragranceModel.getDescription());
            fragranceModelToUpdate.setImage(FragranceModel.getImage());
            return fragranceModelToUpdate;
        } else {
            return null;
        }
    }

    public void deleteFragrance(Integer id) {
        fragranceRepository.deleteById(id);
    }



}
