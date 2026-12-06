package com.renacer.renacer.app.orders.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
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

import com.renacer.renacer.app.orders.models.OrderModel;
import com.renacer.renacer.app.orders.models.DTOs.OrderDTO;
import com.renacer.renacer.app.orders.models.DTOs.OrderItemDTO;
import com.renacer.renacer.app.orders.repository.OrderProofOfPaymentRepository;
import com.renacer.renacer.app.orders.repository.OrderRepository;
import com.renacer.renacer.app.products.models.ProductModel;
import com.renacer.renacer.app.products.repository.ProductRepository;
import com.renacer.renacer.app.users.models.UserModel;
import com.renacer.renacer.app.users.repository.UserRepository;
import com.renacer.renacer.error.exceptions.BadRequestException;
import com.renacer.renacer.util.cloudinary.CloudinaryService;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private OrderProofOfPaymentRepository orderProofOfPaymentRepository;
    @Mock
    private CloudinaryService cloudinaryService;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private OrderService orderService;

    private final UUID userId = UUID.randomUUID();
    private final UUID enOferta = UUID.randomUUID();
    private final UUID ofertaVencida = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(new UserModel()));
        when(productRepository.findById(enOferta)).thenReturn(Optional.of(product(enOferta, 6000.0, 5000.0, null)));
        when(productRepository.findById(ofertaVencida))
                .thenReturn(Optional.of(product(ofertaVencida, 1000.0, 500.0, Instant.parse("2020-01-01T00:00:00Z"))));
        when(orderRepository.save(any(OrderModel.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private static ProductModel product(UUID id, double price, Double salePrice, Instant saleEndsAt) {
        ProductModel p = new ProductModel();
        p.setId(id);
        p.setPrice(price);
        p.setSalePrice(salePrice);
        p.setSaleEndsAt(saleEndsAt);
        return p;
    }

    private static OrderItemDTO item(UUID product, int quantity) {
        OrderItemDTO item = new OrderItemDTO();
        item.setProduct(product);
        item.setQuantity(quantity);
        item.setColor("Blanco");
        item.setAroma("Lavanda");
        return item;
    }

    private OrderDTO order(OrderItemDTO... items) {
        OrderDTO dto = new OrderDTO();
        dto.setUser(userId);
        dto.setOrderItems(List.of(items));
        return dto;
    }

    @Test
    void calculaPreciosYTotalesConElPrecioVigente() {
        OrderModel saved = orderService.saveOrder(order(item(enOferta, 2), item(ofertaVencida, 1)));

        assertEquals(5000f, saved.getOrderItems().get(0).getPrice());
        assertEquals(1000f, saved.getOrderItems().get(1).getPrice());
        assertEquals(11000f, saved.getSubTotal());
        assertEquals(1650f, saved.getTax());
        assertEquals(12650f, saved.getTotal());
        assertEquals(3, saved.getItemsInOrder());
    }

    @Test
    void rechazaCantidadCeroONegativa() {
        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> orderService.saveOrder(order(item(enOferta, 0))));
        assertEquals("La cantidad de cada producto debe ser mayor a cero", ex.getMessage());
        assertThrows(BadRequestException.class, () -> orderService.saveOrder(order(item(enOferta, -1))));
        verify(orderRepository, never()).save(any());
    }

    @Test
    void rechazaPedidoVacio() {
        BadRequestException ex = assertThrows(BadRequestException.class, () -> orderService.saveOrder(order()));
        assertEquals("El pedido no tiene productos", ex.getMessage());
        verify(orderRepository, never()).save(any());
    }
}
