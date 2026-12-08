package com.renacer.renacer.app.products.controllers;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.renacer.renacer.app.products.filters.Availability;
import com.renacer.renacer.app.products.filters.ProductFilter;
import com.renacer.renacer.app.products.filters.Promo;
import com.renacer.renacer.app.products.models.Category;
import com.renacer.renacer.app.products.models.DeleteImageDTO;
import com.renacer.renacer.app.products.models.ProductModel;
import com.renacer.renacer.app.products.models.ProductModelInputDTO;
import com.renacer.renacer.app.products.services.ProductService;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/products")
@AllArgsConstructor
public class ProductController {
    private final ProductService productService;

    /*
     * @GetMapping("/")
     * public ResponseEntity<Iterable<ProductModel>> getAllProducts() {
     * 
     * return new ResponseEntity<>(productService.findAllProducts(), HttpStatus.OK);
     * }
     */

    @GetMapping("/ids")
    public ResponseEntity<Iterable<ProductModel>> getProductsByIds(@RequestParam List<UUID> ids) {
        Iterable<ProductModel> products = productService.findProductByIdInList(ids);
        return new ResponseEntity<>(products, HttpStatus.OK);
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<Iterable<ProductModel>> getAllProductsByCategory(@PathVariable Category category,
            Pageable pageable) {
        Iterable<ProductModel> products = productService.findAllProductsByCategory(category, pageable);
        return new ResponseEntity<>(products, HttpStatus.OK);
    }

    /**
     * Listado del catálogo. category, fragranceId, promo y availability aceptan varios valores
     * (?category=ENVASE&category=MOLDE o ?category=ENVASE,MOLDE).
     */
    @GetMapping("/paginated")
    public ResponseEntity<Iterable<ProductModel>> getAllProducts(Pageable pageable,
            @RequestParam(required = false) List<Category> category,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) List<Integer> fragranceId,
            @RequestParam(required = false) List<Promo> promo,
            @RequestParam(required = false) List<Availability> availability) {
        ProductFilter filter = new ProductFilter(category, minPrice, maxPrice, fragranceId, promo, availability);
        return ResponseEntity.ok(productService.filterProducts(filter, pageable));
    }

    @GetMapping("/search")
    public ResponseEntity<Iterable<ProductModel>> searchProducts(@RequestParam String q, Pageable pageable) {
        return ResponseEntity.ok(productService.searchProducts(q, pageable));
    }

    @GetMapping("/featured")
    public ResponseEntity<Iterable<ProductModel>> getFeaturedProducts(Pageable pageable) {
        return ResponseEntity.ok(productService.findFeaturedProducts(pageable));
    }

    @GetMapping("/id/{id}")
    public ResponseEntity<ProductModel> getProductById(@PathVariable UUID id) {

        return new ResponseEntity<>(productService.findProduct(id), HttpStatus.OK);
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<ProductModel> getProductByName(@PathVariable String name) {

        return new ResponseEntity<>(productService.findProductByName(name), HttpStatus.OK);
    }

    @GetMapping("/slug/{slug}")
    public ResponseEntity<ProductModel> getProductBySlug(@PathVariable String slug) {

        return new ResponseEntity<>(productService.findProductBySlug(slug), HttpStatus.OK);
    }

    @PostMapping(value = "/", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductModel> postProduct(
            @Valid @RequestPart ProductModelInputDTO productModel,
            @RequestPart List<MultipartFile> images) {
        return new ResponseEntity<>(productService.saveProduct(productModel, images), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductModel> putProduct(@PathVariable UUID id,
            @Valid @RequestPart ProductModelInputDTO productModel,
            @RequestPart(required = false) List<MultipartFile> images) {
        if (images == null) {
            images = Collections.emptyList();
        }
        ProductModel updatedProduct = productService.updateProduct(id, productModel, images);
        if (updatedProduct != null) {
            return ResponseEntity.ok(updatedProduct);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}/stock/{stock}")
    public ResponseEntity<ProductModel> putStock(@PathVariable UUID id, @PathVariable int stock) {
        return ResponseEntity.ok(productService.updateStock(id, stock));
    }

    @PutMapping("/{id}/delete-img")
    public ResponseEntity<ProductModel> deleteImageOnProduct(@PathVariable UUID id,
            @Valid @RequestBody DeleteImageDTO image) {
        ProductModel productModel = productService.deleteImageOnProduct(id, image.getUrl());
        return new ResponseEntity<>(productModel, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteProduct(@PathVariable UUID id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok().build();
    }

}
