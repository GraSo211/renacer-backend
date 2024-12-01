package com.renacer.renacer.fragrances.services;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.renacer.renacer.fragrances.models.FragranceModel;
import com.renacer.renacer.fragrances.repository.FragranceRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FragranceService {
    private final FragranceRepository fragranceRepository;

    public Iterable<FragranceModel> findAllFragrances(){
        return fragranceRepository.findAll();
    }

    public Optional<FragranceModel> findByIdFragrance(Integer id){
        return fragranceRepository.findById(id);
    }

    public FragranceModel saveFragrance(FragranceModel fragranceModel){
        return fragranceRepository.save(fragranceModel);
    }

    public FragranceModel updateFragrance(Integer id, FragranceModel fragranceModel){
        Optional<FragranceModel> fragranceModelFinded = fragranceRepository.findById(id);
        if(fragranceModelFinded.isPresent()){
            FragranceModel fragranceModelToUpdate = fragranceModelFinded.get();
            fragranceModelToUpdate.setName(fragranceModel.getName());
            fragranceModelToUpdate.setDescription(fragranceModel.getDescription());
            fragranceModelToUpdate.setImage(fragranceModel.getImage());
            return fragranceModelToUpdate;
        }else{
            return null;
        }
    }
    
    public void deleteFragrance(Integer id){
        fragranceRepository.deleteById(id);
    }



}
