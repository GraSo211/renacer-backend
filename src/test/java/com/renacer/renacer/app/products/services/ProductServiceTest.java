package com.renacer.renacer.app.products.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.renacer.renacer.app.fragrances.repository.FragranceRepository;
import com.renacer.renacer.app.products.models.Category;
import com.renacer.renacer.app.products.models.ProductModel;
import com.renacer.renacer.app.products.models.ProductModelInputDTO;
import com.renacer.renacer.app.products.repository.ProductRepository;
import com.renacer.renacer.error.exceptions.BadRequestException;
import com.renacer.renacer.util.cloudinary.CloudinaryService;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private FragranceRepository fragranceRepository;

    @Mock
    private CloudinaryService cloudinary;

    @InjectMocks
    private ProductService productService;

    private final UUID id = UUID.randomUUID();
    private ProductModel existing;

    @BeforeEach
    void setUp() {
        existing = new ProductModel();
        existing.setId(id);
        existing.setImages(new ArrayList<>());
        existing.setSalePrice(50.0);
        existing.setSaleStartsAt(Instant.parse("2026-12-01T00:00:00Z"));
        existing.setSaleEndsAt(Instant.parse("2026-12-31T00:00:00Z"));
        when(productRepository.findById(id)).thenReturn(Optional.of(existing));
        when(productRepository.save(any(ProductModel.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private ProductModelInputDTO dto(Double price, Double salePrice) {
        ProductModelInputDTO dto = new ProductModelInputDTO();
        dto.setName("Vela Lavanda");
        dto.setDescription("Cera de soja");
        dto.setCategory(Category.ENVASE);
        dto.setPrice(price);
        dto.setSalePrice(salePrice);
        return dto;
    }

    @Test
    void rechazaPrecioDeOfertaMayorOIgual() {
        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> productService.saveProduct(dto(100.0, 100.0), List.of()));
        assertEquals("El precio de oferta debe ser menor al precio", ex.getMessage());
        verify(productRepository, never()).save(any());
    }

    @Test
    void rechazaPrecioDeOfertaCeroONegativo() {
        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> productService.saveProduct(dto(100.0, 0.0), List.of()));
        assertEquals("El precio de oferta debe ser mayor a cero", ex.getMessage());
        assertThrows(BadRequestException.class, () -> productService.saveProduct(dto(100.0, -5.0), List.of()));
        verify(productRepository, never()).save(any());
    }

    @Test
    void rechazaFinAnteriorAlInicio() {
        ProductModelInputDTO dto = dto(100.0, 80.0);
        dto.setSaleStartsAt(Instant.parse("2026-12-10T00:00:00Z"));
        dto.setSaleEndsAt(Instant.parse("2026-12-09T00:00:00Z"));
        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> productService.updateProduct(id, dto, List.of()));
        assertEquals("La fecha de fin de la oferta debe ser posterior a la de inicio", ex.getMessage());
        verify(productRepository, never()).save(any());
    }

    @Test
    void guardaFechasDeOferta() {
        ProductModelInputDTO dto = dto(100.0, 80.0);
        Instant start = Instant.parse("2026-12-10T03:00:00Z");
        Instant end = Instant.parse("2026-12-13T02:59:00Z");
        Instant newUntil = Instant.parse("2027-01-05T03:00:00Z");
        dto.setSaleStartsAt(start);
        dto.setSaleEndsAt(end);
        dto.setNewUntil(newUntil);

        productService.updateProduct(id, dto, List.of());

        ArgumentCaptor<ProductModel> saved = ArgumentCaptor.forClass(ProductModel.class);
        verify(productRepository).save(saved.capture());
        assertEquals(80.0, saved.getValue().getSalePrice());
        assertEquals(start, saved.getValue().getSaleStartsAt());
        assertEquals(end, saved.getValue().getSaleEndsAt());
        assertEquals(newUntil, saved.getValue().getNewUntil());
    }

    @Test
    void limpiaOferta() {
        productService.updateProduct(id, dto(100.0, null), List.of());

        ArgumentCaptor<ProductModel> saved = ArgumentCaptor.forClass(ProductModel.class);
        verify(productRepository).save(saved.capture());
        assertNull(saved.getValue().getSalePrice());
        assertNull(saved.getValue().getSaleStartsAt());
        assertNull(saved.getValue().getSaleEndsAt());
    }
}
