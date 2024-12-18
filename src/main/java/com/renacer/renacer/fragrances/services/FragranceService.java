package com.renacer.renacer.fragrances.services;

import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.renacer.renacer.error.exceptions.NotFoundException;
import com.renacer.renacer.fragrances.models.FragranceModel;
import com.renacer.renacer.fragrances.models.FragranceModelInputDTO;
import com.renacer.renacer.fragrances.models.FragranceModelOutputDTO;
import com.renacer.renacer.fragrances.repository.FragranceRepository;
import com.renacer.renacer.util.CloudinaryService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FragranceService {
    private final FragranceRepository fragranceRepository;
    private final CloudinaryService cloudinaryService;

    public Iterable<FragranceModelOutputDTO> findAllFragrances() {
        Iterable<FragranceModel> fragrancesModel = fragranceRepository.findAll();
        return StreamSupport.stream(fragrancesModel.spliterator(), false).map(this::convertToFragranceModelDTO)
                .collect(Collectors.toList());
    }

    public FragranceModelOutputDTO findByIdFragrance(Integer id) {
        return fragranceRepository.findById(id)
                .map(this::convertToFragranceModelDTO)
                .orElseThrow(() -> new NotFoundException("Fragrance", id.toString()));
    }

    public FragranceModelOutputDTO saveFragrance(FragranceModelInputDTO fragranceModelInputDTO, MultipartFile image) {
        String url = cloudinaryService.uploadFile(image);
        FragranceModelOutputDTO fragranceModelOutputDTO = new FragranceModelOutputDTO();
        fragranceModelOutputDTO.setName(fragranceModelInputDTO.getName());
        fragranceModelOutputDTO.setDescription(fragranceModelInputDTO.getDescription());
        fragranceModelOutputDTO.setImage(url);
        return convertToFragranceModelDTO(fragranceRepository.save(convertToFragranceModel(fragranceModelOutputDTO)));
    }

    public FragranceModelOutputDTO updateFragrance(Integer id, FragranceModelOutputDTO fragranceModelOutputDTO) {
        Optional<FragranceModel> fragranceModelFinded = fragranceRepository.findById(id);
        if (fragranceModelFinded.isPresent()) {
            FragranceModel fragranceModelToUpdate = fragranceModelFinded.get();
            fragranceModelToUpdate.setName(fragranceModelOutputDTO.getName());
            fragranceModelToUpdate.setDescription(fragranceModelOutputDTO.getDescription());
            fragranceModelToUpdate.setImage(fragranceModelOutputDTO.getImage());
            return convertToFragranceModelDTO(fragranceModelToUpdate);
        } else {
            return null;
        }
    }

    public void deleteFragrance(Integer id) {
        fragranceRepository.deleteById(id);
    }

    public FragranceModel convertToFragranceModel(FragranceModelOutputDTO fragranceModelOutputDTO) {
        FragranceModel fragranceModel = new FragranceModel();
        fragranceModel.setName(fragranceModelOutputDTO.getName());
        fragranceModel.setDescription(fragranceModelOutputDTO.getDescription());
        fragranceModel.setImage(fragranceModelOutputDTO.getImage());
        return fragranceModel;
    }

    public FragranceModelOutputDTO convertToFragranceModelDTO(FragranceModel fragranceModel) {
        FragranceModelOutputDTO fragranceModelOutputDTO = new FragranceModelOutputDTO();
        fragranceModelOutputDTO.setName(fragranceModel.getName());
        fragranceModelOutputDTO.setDescription(fragranceModel.getDescription());
        fragranceModelOutputDTO.setImage(fragranceModel.getImage());
        return fragranceModelOutputDTO;

    }

}
