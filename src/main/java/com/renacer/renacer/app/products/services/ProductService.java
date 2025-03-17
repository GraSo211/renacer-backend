package com.renacer.renacer.app.products.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.github.slugify.Slugify;
import com.renacer.renacer.app.products.models.Category;
import com.renacer.renacer.app.products.models.ProductModel;
import com.renacer.renacer.app.products.models.ProductModelInputDTO;
import com.renacer.renacer.app.products.repository.ProductRepository;
import com.renacer.renacer.error.exceptions.NotFoundException;
import com.renacer.renacer.util.cloudinary.CloudinaryService;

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

    public Iterable<ProductModel> findProductByIdInList(List<UUID> ids) {
        return productRepository.findByIdIn(ids);
    }

    public ProductModel findProductByName(String name) {
        return productRepository.findByName(name)
                .orElseThrow(() -> new NotFoundException("Product", name));

    }

    public ProductModel findProductBySlug(String slug) {
        return productRepository.findBySlug(slug)
                .orElseThrow(() -> new NotFoundException("Product", slug));

    }

    public ProductModel saveProduct(ProductModelInputDTO productModelInputDTO, List<MultipartFile> images) {

        List<String> arrayImage = new ArrayList<>();
        for (int i = 0; i < images.size(); i++) {
            String url = cloudinary.uploadFile(images.get(i), "image", "products");
            arrayImage.add(url);
        }

        ProductModel productModel = new ProductModel();
        productModel.setName(productModelInputDTO.getName());
        productModel.setDescription(productModelInputDTO.getDescription());
        productModel.setCategory(productModelInputDTO.getCategory());
        productModel.setImages(arrayImage);
        productModel.setSlug(generateSlug(productModelInputDTO.getName(), productModelInputDTO.getCategory()));
        System.out.println(productModel);
        productModel.setPrice(productModelInputDTO.getPrice());

        return productRepository.save(productModel);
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
            product.setSlug(generateSlug(productModelDTO.getName(), productModelDTO.getCategory()));

            return productRepository.save(product);
        } else {
            return null;
        }

    }

    public void deleteProduct(UUID id) {
        productRepository.deleteById(id);
    }

    private String generateSlug(String name, Category category) {
        Slugify slg = Slugify.builder().build();
        String slug = slg.slugify(category.toString() + " " + name);
        System.out.println(slug);
        return slug;

    }

}
