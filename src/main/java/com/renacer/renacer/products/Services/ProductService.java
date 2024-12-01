package com.renacer.renacer.products.Services;

import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.springframework.stereotype.Service;

import com.renacer.renacer.products.models.ProductModel;
import com.renacer.renacer.products.models.ProductModelDTO;
import com.renacer.renacer.products.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService {
    
    private final ProductRepository productRepository;

    public Iterable<ProductModelDTO> findAllProducts(){
        Iterable<ProductModel> productsModel= productRepository.findAll();
        return StreamSupport.stream(productsModel.spliterator(), false).map(this::convertToProductModelDTO).collect(Collectors.toList());
    }

    public ProductModelDTO findProduct(UUID id){
        Optional<ProductModel> productModel = productRepository.findById(id);
        if(productModel.isPresent()){
            ProductModel product = productModel.get();
            ProductModelDTO productModelDTO = convertToProductModelDTO(product);
            return productModelDTO;
        }else{
            throw new RuntimeException("Product not found with id: " + id);
        }
    }


    public ProductModelDTO saveProduct(ProductModelDTO productModelDTO){
        return convertToProductModelDTO(productRepository.save(convertToProductModel(productModelDTO)));
    }

    public ProductModelDTO updateProduct(UUID id, ProductModelDTO productModelDTO){
        Optional<ProductModel> productModelFinded =  productRepository.findById(id);
        if(productModelFinded.isPresent()){
            
            ProductModel product = productModelFinded.get();
            product.setName(productModelDTO.getName());
            product.setDescription(productModelDTO.getDescription());
            product.setCategory(productModelDTO.getCategory());
            product.setImage(productModelDTO.getImage());
            product.setPrice(productModelDTO.getPrice());
            return convertToProductModelDTO(productRepository.save(product));
        }else{
            return null;
        }
        
    }

    public void deleteProduct(UUID id){
        productRepository.deleteById(id);
    }

    public ProductModel convertToProductModel(ProductModelDTO productModelDTO){
        ProductModel productModel = new ProductModel();
        productModel.setName(productModelDTO.getName());
        productModel.setDescription(productModelDTO.getDescription());
        productModel.setCategory(productModelDTO.getCategory());
        productModel.setImage(productModelDTO.getImage());
        productModel.setPrice(productModelDTO.getPrice());
        return productModel;
    }

    public ProductModelDTO convertToProductModelDTO(ProductModel productModel){
        ProductModelDTO productModelDTO = new ProductModelDTO();
        productModelDTO.setName(productModel.getName());
        productModelDTO.setDescription(productModel.getDescription());
        productModelDTO.setCategory(productModel.getCategory());
        productModelDTO.setImage(productModel.getImage());
        productModelDTO.setPrice(productModel.getPrice());
        return productModelDTO;
    }

}
