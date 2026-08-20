package com.renacer.renacer.app.products.services;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.github.slugify.Slugify;
import com.renacer.renacer.app.fragrances.models.FragranceModel;
import com.renacer.renacer.app.fragrances.repository.FragranceRepository;
import com.renacer.renacer.app.products.models.Category;
import com.renacer.renacer.app.products.models.ProductBadge;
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
    private final FragranceRepository fragranceRepository;
    private final CloudinaryService cloudinary;

    public Iterable<ProductModel> findAllProducts() {
        Iterable<ProductModel> productsModel = productRepository.findAll();
        return productsModel;
    }

    public Iterable<ProductModel> findAllProductsPaginated(Pageable pageable) {
        Iterable<ProductModel> productsModel = productRepository.findAllProductsPaginated(pageable);
        return productsModel;
    }

    public Page<ProductModel> searchProducts(String q, Pageable pageable) {
        return productRepository.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(q, q, pageable);
    }

    public Page<ProductModel> findFeaturedProducts(Pageable pageable) {
        return productRepository.findByFeaturedTrue(pageable);
    }

    public Page<ProductModel> filterProducts(Category category, Double minPrice, Double maxPrice, Integer fragranceId,
            Pageable pageable) {
        return productRepository.filterProducts(category, minPrice, maxPrice, fragranceId, pageable);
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
        productModel.setFragrances(resolveFragrances(productModelInputDTO.getFragranceIds()));
        productModel.setBadge(deriveBadge(productModelInputDTO.getBadge(), productModelInputDTO.getSalePrice(),
                productModelInputDTO.getPrice(), null));

        return productRepository.save(productModel);
    }

    public ProductModel updateProduct(UUID id, ProductModelInputDTO productModelDTO, List<MultipartFile> images) {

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
        product.setFragrances(resolveFragrances(productModelDTO.getFragranceIds()));
        product.setBadge(deriveBadge(productModelDTO.getBadge(), productModelDTO.getSalePrice(),
                productModelDTO.getPrice(), product.getCreated_at()));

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

    public void deleteProduct(UUID id) {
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

    private ProductBadge deriveBadge(ProductBadge explicitBadge, Double salePrice, Double price, Date createdAt) {
        if (explicitBadge != null) {
            return explicitBadge;
        }
        if (salePrice != null && price != null && salePrice < price) {
            return ProductBadge.OFERTA;
        }
        if (createdAt != null && isWithinDays(createdAt, 30)) {
            return ProductBadge.NUEVO;
        }
        return null;
    }

    private boolean isWithinDays(Date date, int days) {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_YEAR, -days);
        return !date.before(calendar.getTime());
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
