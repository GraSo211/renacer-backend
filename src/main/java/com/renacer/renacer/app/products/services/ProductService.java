package com.renacer.renacer.app.products.services;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.github.slugify.Slugify;
import com.renacer.renacer.app.fragrances.models.FragranceModel;
import com.renacer.renacer.app.fragrances.repository.FragranceRepository;
import com.renacer.renacer.app.products.filters.ProductFilter;
import com.renacer.renacer.app.products.filters.ProductSpecifications;
import com.renacer.renacer.app.products.models.Category;
import com.renacer.renacer.app.products.models.ProductModel;
import com.renacer.renacer.app.products.models.ProductModelInputDTO;
import com.renacer.renacer.app.products.repository.ProductRepository;
import com.renacer.renacer.app.products.search.ProductSearchEngine;
import com.renacer.renacer.app.reviews.repository.ReviewRepository;
import com.renacer.renacer.error.exceptions.BadRequestException;
import com.renacer.renacer.error.exceptions.NotFoundException;
import com.renacer.renacer.util.cloudinary.CloudinaryService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final FragranceRepository fragranceRepository;
    private final CloudinaryService cloudinary;
    private final ReviewRepository reviewRepository;

    public Iterable<ProductModel> findAllProducts() {
        Iterable<ProductModel> productsModel = productRepository.findAll();
        return productsModel;
    }

    /**
     * Búsqueda tolerante a errores de tipeo, tildes, plurales y sinónimos.
     * El catálogo es chico, así que se evalúa en memoria y se pagina a mano.
     */
    @Transactional(readOnly = true)
    public Page<ProductModel> searchProducts(String q, Pageable pageable) {
        List<ProductModel> all = new ArrayList<>();
        productRepository.findAll().forEach(all::add);

        List<ProductModel> matches = ProductSearchEngine.search(q, all, ProductService::searchFields);

        int start = (int) Math.min(pageable.getOffset(), matches.size());
        int end = Math.min(start + pageable.getPageSize(), matches.size());
        return new PageImpl<>(matches.subList(start, end), pageable, matches.size());
    }

    private static List<ProductSearchEngine.Field> searchFields(ProductModel product) {
        List<ProductSearchEngine.Field> fields = new ArrayList<>();
        fields.add(new ProductSearchEngine.Field(product.getName(), 3.0));
        if (product.getCategory() != null) {
            fields.add(new ProductSearchEngine.Field(product.getCategory().name(), 2.0));
        }
        if (product.getFragrances() != null) {
            for (FragranceModel fragrance : product.getFragrances()) {
                fields.add(new ProductSearchEngine.Field(fragrance.getName(), 2.0));
                fields.add(new ProductSearchEngine.Field(fragrance.getIntention(), 1.5));
            }
        }
        fields.add(new ProductSearchEngine.Field(product.getDescription(), 1.0));
        return fields;
    }

    public Page<ProductModel> findFeaturedProducts(Pageable pageable) {
        return productRepository.findByFeaturedTrue(pageable);
    }

    public Page<ProductModel> filterProducts(ProductFilter filter, Pageable pageable) {
        return productRepository.findAll(ProductSpecifications.from(filter), pageable);
    }

    public ProductModel findProduct(UUID id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product", id.toString()));

    }

    public Iterable<ProductModel> findAllProductsByCategory(Category category, Pageable pageable) {

        return productRepository.findByCategory(category, pageable);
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
        validatePromo(productModelInputDTO);

        List<String> arrayImage = new ArrayList<>();
        for (int i = 0; i < images.size(); i++) {
            String url = cloudinary.uploadFile(images.get(i), "image", "renacer/products");
            arrayImage.add(url);
        }

        ProductModel productModel = new ProductModel();
        productModel.setName(productModelInputDTO.getName());
        productModel.setDescription(productModelInputDTO.getDescription());
        productModel.setCategory(productModelInputDTO.getCategory());
        productModel.setImages(arrayImage);
        productModel.setSlug(generateSlug(productModelInputDTO.getName(), productModelInputDTO.getCategory()));
        productModel.setPrice(productModelInputDTO.getPrice());
        productModel.setStock(productModelInputDTO.getStock());
        productModel.setFeatured(productModelInputDTO.getFeatured() != null ? productModelInputDTO.getFeatured() : false);
        productModel.setSalePrice(productModelInputDTO.getSalePrice());
        productModel.setSaleStartsAt(productModelInputDTO.getSaleStartsAt());
        productModel.setSaleEndsAt(productModelInputDTO.getSaleEndsAt());
        productModel.setNewUntil(productModelInputDTO.getNewUntil());
        productModel.setFragrances(resolveFragrances(productModelInputDTO.getFragranceIds()));

        return productRepository.save(productModel);
    }

    public ProductModel updateProduct(UUID id, ProductModelInputDTO productModelDTO, List<MultipartFile> images) {
        validatePromo(productModelDTO);

        // buscamos producto
        ProductModel product = findProduct(id);

        // obtenemos las imagenes ya existentes del producto
        List<String> productImages = product.getImages();

        // agregamos nuevas imagenes
        for (int i = 0; i < images.size(); i++) {
            String url = cloudinary.uploadFile(images.get(i), "image", "renacer/products");
            productImages.add(url);
        }

        product.setName(productModelDTO.getName());
        product.setDescription(productModelDTO.getDescription());
        product.setCategory(productModelDTO.getCategory());
        product.setImages(productImages);
        product.setPrice(productModelDTO.getPrice());
        product.setSlug(generateSlug(productModelDTO.getName(), productModelDTO.getCategory()));
        product.setStock(productModelDTO.getStock());
        product.setFeatured(productModelDTO.getFeatured() != null ? productModelDTO.getFeatured() : false);
        product.setSalePrice(productModelDTO.getSalePrice());
        product.setSaleStartsAt(productModelDTO.getSaleStartsAt());
        product.setSaleEndsAt(productModelDTO.getSaleEndsAt());
        product.setNewUntil(productModelDTO.getNewUntil());
        product.setFragrances(resolveFragrances(productModelDTO.getFragranceIds()));

        return productRepository.save(product);

    }

    public ProductModel deleteImageOnProduct(UUID id, String url) {
        ProductModel product = findProduct(id);
        String image = extractPublicId(url);
        List<String> images = product.getImages();
        images.remove(url);
        product.setImages(images);

        cloudinary.deleteFile(image);

        return productRepository.save(product);

    }

    /** Cambia solo el stock, sin pasar por el formulario completo del producto. */
    public ProductModel updateStock(UUID id, int stock) {
        if (stock < 0) {
            throw new BadRequestException("El stock no puede ser negativo");
        }
        ProductModel product = findProduct(id);
        product.setStock(stock);
        return productRepository.save(product);
    }

    @Transactional
    public void deleteProduct(UUID id) {
        reviewRepository.deleteByProductId(id);
        productRepository.deleteById(id);
    }

    private String generateSlug(String name, Category category) {
        Slugify slg = Slugify.builder().build();
        String slug = slg.slugify(category.toString() + " " + name);
        return slug;

    }

    private List<FragranceModel> resolveFragrances(List<Integer> fragranceIds) {
        if (fragranceIds == null || fragranceIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<FragranceModel> fragrances = new ArrayList<>();
        fragranceRepository.findAllById(fragranceIds).forEach(fragrances::add);
        return fragrances;
    }

    /** Sin precio de oferta no se valida nada: las fechas sueltas no tienen efecto. */
    private void validatePromo(ProductModelInputDTO dto) {
        Double salePrice = dto.getSalePrice();
        if (salePrice == null) {
            return;
        }
        if (salePrice <= 0) {
            throw new BadRequestException("El precio de oferta debe ser mayor a cero");
        }
        if (dto.getPrice() != null && salePrice >= dto.getPrice()) {
            throw new BadRequestException("El precio de oferta debe ser menor al precio");
        }
        if (dto.getSaleStartsAt() != null && dto.getSaleEndsAt() != null
                && !dto.getSaleEndsAt().isAfter(dto.getSaleStartsAt())) {
            throw new BadRequestException("La fecha de fin de la oferta debe ser posterior a la de inicio");
        }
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
