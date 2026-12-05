package com.renacer.renacer.app.fragrances.services;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.renacer.renacer.app.fragrances.models.FragranceModel;
import com.renacer.renacer.app.fragrances.models.FragranceModelInputDTO;
import com.renacer.renacer.app.fragrances.repository.FragranceRepository;
import com.renacer.renacer.app.products.models.ProductModel;
import com.renacer.renacer.app.products.models.ProductModelInputDTO;
import com.renacer.renacer.error.exceptions.NotFoundException;
import com.renacer.renacer.util.cloudinary.CloudinaryService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FragranceService {
    private final FragranceRepository fragranceRepository;
    private final CloudinaryService cloudinary;

    public Iterable<FragranceModel> findAllFragrances() {
        Iterable<FragranceModel> fragrancesModel = fragranceRepository.findAll();
        return fragrancesModel;
    }

    public Iterable<FragranceModel> findAllFragrancesPaginated(Pageable pageable) {
        Iterable<FragranceModel> fragranceModel = fragranceRepository.findAllFragrancesPaginated(pageable);
        return fragranceModel;
    }

    public FragranceModel findByIdFragrance(Integer id) {
        return fragranceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Fragrance", id.toString()));
    }

    public FragranceModel saveFragrance(FragranceModelInputDTO fragranceModelInputDTO, MultipartFile image) {
        String url = cloudinary.uploadFile(image, "image", "renacer/fragrances");
        FragranceModel FragranceModel = new FragranceModel();
        FragranceModel.setName(fragranceModelInputDTO.getName());
        FragranceModel.setDescription(fragranceModelInputDTO.getDescription());
        FragranceModel.setImage(url);
        FragranceModel.setIntention(normalizeIntention(fragranceModelInputDTO.getIntention()));
        return fragranceRepository.save(FragranceModel);
    }

    public FragranceModel updateFragrance(Integer id, FragranceModelInputDTO fragranceModelDTO, MultipartFile image) {

        // buscamos aroma
        FragranceModel fragrance = findByIdFragrance(id);

        if (image != null) {
            String url = cloudinary.uploadFile(image, "image", "renacer/products");

            String urlToDelete = fragrance.getImage();
            cloudinary.deleteFile(extractPublicId(urlToDelete));
            fragrance.setImage(url);
        }

        fragrance.setName(fragranceModelDTO.getName());
        fragrance.setDescription(fragranceModelDTO.getDescription());
        fragrance.setIntention(normalizeIntention(fragranceModelDTO.getIntention()));

        return fragranceRepository.save(fragrance);

    }

    /** Recorta los espacios de la intención; vacía o en blanco se guarda como null. */
    static String normalizeIntention(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public void deleteFragrance(Integer id) {
        fragranceRepository.deleteById(id);
    }

    public String extractPublicId(String url) {
        String[] urlSplited = url.split("/");
        StringBuilder publicId = new StringBuilder();

        for (int i = 7; i < urlSplited.length; i++) {
            publicId.append(urlSplited[i]);
            if (i != urlSplited.length - 1) {
                publicId.append("/");
            }
        }

        publicId.setLength(publicId.length() - 4);

        return publicId.toString();
    }

}
