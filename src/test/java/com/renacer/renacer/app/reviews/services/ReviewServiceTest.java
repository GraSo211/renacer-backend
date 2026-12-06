package com.renacer.renacer.app.reviews.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.access.AccessDeniedException;

import com.renacer.renacer.app.orders.repository.OrderRepository;
import com.renacer.renacer.app.products.models.ProductModel;
import com.renacer.renacer.app.products.repository.ProductRepository;
import com.renacer.renacer.app.reviews.models.ReviewInputDTO;
import com.renacer.renacer.app.reviews.models.ReviewModel;
import com.renacer.renacer.app.reviews.repository.ReviewRepository;
import com.renacer.renacer.app.users.models.UserModel;
import com.renacer.renacer.error.exceptions.NotFoundException;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private ReviewService reviewService;

    private final UserModel comprador = usuario();
    private final UserModel otro = usuario();
    private final ProductModel producto = new ProductModel();

    private static UserModel usuario() {
        UserModel u = new UserModel();
        u.setId(UUID.randomUUID());
        u.setUsername("user" + u.getId().toString().substring(0, 4));
        return u;
    }

    private static ReviewInputDTO input(int rating, String comment) {
        ReviewInputDTO dto = new ReviewInputDTO();
        dto.setRating(rating);
        dto.setComment(comment);
        return dto;
    }

    @BeforeEach
    void setUp() {
        producto.setId(UUID.randomUUID());
        when(productRepository.findById(producto.getId())).thenReturn(Optional.of(producto));
        when(orderRepository.hasPurchased(comprador.getId(), producto.getId())).thenReturn(true);
        when(orderRepository.hasPurchased(otro.getId(), producto.getId())).thenReturn(false);
        when(reviewRepository.save(any(ReviewModel.class))).thenAnswer(inv -> inv.getArgument(0));
        when(reviewRepository.findByProductIdAndUserId(any(), any())).thenReturn(Optional.empty());
    }

    @Test
    void quienComproPuedeReseniarYSeActualizaElPromedio() {
        when(reviewRepository.countByProductId(producto.getId())).thenReturn(2L);
        when(reviewRepository.averageRating(producto.getId())).thenReturn(4.25);

        ReviewModel saved = reviewService.saveReview(producto.getId(), input(5, "  Hermosa vela  "), comprador);

        assertEquals(5, saved.getRating());
        assertEquals("Hermosa vela", saved.getComment());
        assertSame(comprador, saved.getUser());
        assertEquals(2, producto.getReviewCount());
        assertEquals(4.3, producto.getRating());
        verify(productRepository).save(producto);
    }

    @Test
    void quienNoComproNoPuedeReseniar() {
        assertThrows(AccessDeniedException.class,
                () -> reviewService.saveReview(producto.getId(), input(5, "Genial"), otro));
        verify(reviewRepository, never()).save(any());
    }

    @Test
    void productoInexistente() {
        assertThrows(NotFoundException.class,
                () -> reviewService.saveReview(UUID.randomUUID(), input(5, null), comprador));
    }

    @Test
    void segundaReseniaReemplazaLaAnterior() {
        ReviewModel existente = new ReviewModel();
        existente.setId(UUID.randomUUID());
        existente.setUser(comprador);
        existente.setRating(2);
        existente.setComment("Meh");
        when(reviewRepository.findByProductIdAndUserId(producto.getId(), comprador.getId()))
                .thenReturn(Optional.of(existente));

        ReviewModel saved = reviewService.saveReview(producto.getId(), input(4, "   "), comprador);

        assertSame(existente, saved);
        assertEquals(4, saved.getRating());
        assertNull(saved.getComment());
    }

    @Test
    void findMineIndicaSiPuedeReseniar() {
        assertTrue(reviewService.findMine(producto.getId(), comprador).canReview());
        assertFalse(reviewService.findMine(producto.getId(), otro).canReview());
    }

    @Test
    void soloElAutorOAdminBorra() {
        ReviewModel resenia = new ReviewModel();
        resenia.setId(UUID.randomUUID());
        resenia.setUser(comprador);
        resenia.setProduct(producto);
        when(reviewRepository.findById(resenia.getId())).thenReturn(Optional.of(resenia));

        assertThrows(AccessDeniedException.class, () -> reviewService.deleteReview(resenia.getId(), otro, false));
        verify(reviewRepository, never()).delete(any());

        reviewService.deleteReview(resenia.getId(), otro, true);
        verify(reviewRepository).delete(resenia);
        assertEquals(0, producto.getReviewCount());
        assertNull(producto.getRating());
    }
}
