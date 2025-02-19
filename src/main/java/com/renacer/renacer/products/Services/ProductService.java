package com.renacer.renacer.products.Services;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.renacer.renacer.error.exceptions.NotFoundException;
import com.renacer.renacer.products.models.ProductModel;
import com.renacer.renacer.products.models.ProductModelInputDTO;
import com.renacer.renacer.products.repository.ProductRepository;
import com.renacer.renacer.util.CloudinaryService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CloudinaryService cloudinary;

    public Iterable<ProductModel> findAllProducts() {
        Iterable<ProductModel> productsModel = productRepository.findAll();
        return productsModel;
    }

    public Iterable<ProductModel> findAllProductsPaginated(Pageable pageable) {
        Iterable<ProductModel> productsModel = productRepository.findAllProductsPaginated(pageable);
        return productsModel;
    }

    public ProductModel findProduct(UUID id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product", id.toString()));

    }

    public ProductModel findProductByName(String name) {
        return productRepository.findByName(name)
                .orElseThrow(() -> new NotFoundException("Product", name));

    }

    public ProductModel saveProduct(ProductModelInputDTO productModelInputDTO, List<MultipartFile> images) {

        List<String> arrayImage = new ArrayList<>();
        for (int i = 0; i < images.size(); i++) {
            String url = cloudinary.uploadFile(images.get(i));
            arrayImage.add(url);
        }

        ProductModel ProductModel = new ProductModel();
        ProductModel.setName(productModelInputDTO.getName());
        ProductModel.setDescription(productModelInputDTO.getDescription());
        ProductModel.setCategory(productModelInputDTO.getCategory());
        ProductModel.setImages(arrayImage);
        ProductModel.setPrice(productModelInputDTO.getPrice());

        return productRepository.save(ProductModel);
    }

    public ProductModel updateProduct(UUID id, ProductModel productModelDTO) {
        Optional<ProductModel> productModelFinded = productRepository.findById(id);
        if (productModelFinded.isPresent()) {

            ProductModel product = productModelFinded.get();
            product.setName(productModelDTO.getName());
            product.setDescription(productModelDTO.getDescription());
            product.setCategory(productModelDTO.getCategory());
            product.setImages(productModelDTO.getImages());
            product.setPrice(productModelDTO.getPrice());
            return productRepository.save(product);
        } else {
            return null;
        }

    }

    public void deleteProduct(UUID id) {
        productRepository.deleteById(id);
    }

}
