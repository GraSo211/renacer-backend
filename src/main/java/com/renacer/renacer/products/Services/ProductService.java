package com.renacer.renacer.products.Services;

import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.renacer.renacer.error.exceptions.NotFoundException;
import com.renacer.renacer.products.models.ProductModel;
import com.renacer.renacer.products.models.ProductModelInputDTO;
import com.renacer.renacer.products.models.ProductModelOutputDTO;
import com.renacer.renacer.products.repository.ProductRepository;
import com.renacer.renacer.util.CloudinaryService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CloudinaryService cloudinary;

    public Iterable<ProductModelOutputDTO> findAllProducts() {
        Iterable<ProductModel> productsModel = productRepository.findAll();
        return StreamSupport.stream(productsModel.spliterator(), false).map(this::convertToProductModelDTO)
                .collect(Collectors.toList());
    }

    public ProductModelOutputDTO findProduct(UUID id) {
        return productRepository.findById(id)
                .map(this::convertToProductModelDTO)
                .orElseThrow(() -> new NotFoundException("Product", id.toString()));

    }

    public ProductModelOutputDTO saveProduct(ProductModelInputDTO productModelInputDTO, MultipartFile image) {
        String url = cloudinary.uploadFile(image);
        ProductModelOutputDTO productModelOutputDTO = new ProductModelOutputDTO();
        productModelOutputDTO.setName(productModelInputDTO.getName());
        productModelOutputDTO.setDescription(productModelInputDTO.getDescription());
        productModelOutputDTO.setCategory(productModelInputDTO.getCategory());
        productModelOutputDTO.setImage(url);
        productModelOutputDTO.setPrice(productModelInputDTO.getPrice());

        return convertToProductModelDTO(productRepository.save(convertToProductModel(productModelOutputDTO)));
    }

    public ProductModelOutputDTO updateProduct(UUID id, ProductModelOutputDTO productModelDTO) {
        Optional<ProductModel> productModelFinded = productRepository.findById(id);
        if (productModelFinded.isPresent()) {

            ProductModel product = productModelFinded.get();
            product.setName(productModelDTO.getName());
            product.setDescription(productModelDTO.getDescription());
            product.setCategory(productModelDTO.getCategory());
            product.setImage(productModelDTO.getImage());
            product.setPrice(productModelDTO.getPrice());
            return convertToProductModelDTO(productRepository.save(product));
        } else {
            return null;
        }

    }

    public void deleteProduct(UUID id) {
        productRepository.deleteById(id);
    }

    public ProductModel convertToProductModel(ProductModelOutputDTO productModelDTO) {
        ProductModel productModel = new ProductModel();
        productModel.setName(productModelDTO.getName());
        productModel.setDescription(productModelDTO.getDescription());
        productModel.setCategory(productModelDTO.getCategory());
        productModel.setImage(productModelDTO.getImage());

        productModel.setPrice(productModelDTO.getPrice());
        return productModel;
    }

    public ProductModelOutputDTO convertToProductModelDTO(ProductModel productModel) {
        ProductModelOutputDTO productModelDTO = new ProductModelOutputDTO();
        productModelDTO.setName(productModel.getName());
        productModelDTO.setDescription(productModel.getDescription());
        productModelDTO.setCategory(productModel.getCategory());
        productModelDTO.setImage(productModel.getImage());
        productModelDTO.setPrice(productModel.getPrice());
        return productModelDTO;
    }

}
