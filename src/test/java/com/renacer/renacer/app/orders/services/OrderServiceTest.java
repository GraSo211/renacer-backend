package com.renacer.renacer.app.orders.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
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
import com.renacer.renacer.error.exceptions.PriceChangedException;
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
    @Mock
    private com.renacer.renacer.app.coupons.services.CouponService couponService;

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
        p.setName("Vela " + id.toString().substring(0, 4));
        p.setStock(10);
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

    private ProductModel stub(double price, Integer stock) {
        ProductModel p = product(UUID.randomUUID(), price, null, null);
        p.setStock(stock);
        when(productRepository.findById(p.getId())).thenReturn(Optional.of(p));
        return p;
    }

    @Test
    void rechazaItemSinProducto() {
        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> orderService.saveOrder(order(item(null, 1))));
        assertEquals("Cada ítem del pedido debe indicar un producto", ex.getMessage());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void rechazaProductoSinPrecio() {
        ProductModel sinPrecio = stub(1000.0, 10);
        sinPrecio.setPrice(null);
        assertNull(sinPrecio.getFinalPrice());
        assertThrows(BadRequestException.class, () -> orderService.saveOrder(order(item(sinPrecio.getId(), 1))));
        verify(orderRepository, never()).save(any());
    }

    @Test
    void rechazaProductoAgotadoOSinStockSuficiente() {
        ProductModel agotado = stub(1000.0, 0);
        ProductModel sinStockCargado = stub(1000.0, null);
        ProductModel quedanDos = stub(1000.0, 2);

        assertThrows(BadRequestException.class, () -> orderService.saveOrder(order(item(agotado.getId(), 1))));
        assertThrows(BadRequestException.class, () -> orderService.saveOrder(order(item(sinStockCargado.getId(), 1))));
        // Dos ítems del mismo producto (distinto aroma) suman 3 > 2 en stock.
        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> orderService.saveOrder(order(item(quedanDos.getId(), 2), item(quedanDos.getId(), 1))));
        assertEquals("Solo quedan 2 unidades de " + quedanDos.getName(), ex.getMessage());
        assertThrows(BadRequestException.class,
                () -> orderService.saveOrder(order(item(quedanDos.getId(), Integer.MAX_VALUE))));
        verify(orderRepository, never()).save(any());
    }

    @Test
    void rechazaSiElPrecioQueVioElClienteYaNoEsElVigente() {
        OrderItemDTO vioOferta = item(ofertaVencida, 1);
        vioOferta.setExpectedPrice(500.0);

        PriceChangedException ex = assertThrows(PriceChangedException.class,
                () -> orderService.saveOrder(order(vioOferta)));
        assertEquals(1000.0, ex.getPrices().get(ofertaVencida));
        verify(orderRepository, never()).save(any());
    }

    @Test
    void aceptaElPedidoSiElPrecioEsperadoCoincide() {
        OrderItemDTO vioOferta = item(enOferta, 1);
        vioOferta.setExpectedPrice(5000.0);

        assertEquals(5750f, orderService.saveOrder(order(vioOferta)).getTotal());
    }

    @Test
    void redondeaImpuestosYTotalACentavos() {
        ProductModel vela = stub(12.99, 10);

        OrderModel saved = orderService.saveOrder(order(item(vela.getId(), 1)));

        assertEquals(12.99f, saved.getSubTotal());
        assertEquals(1.95f, saved.getTax());
        assertEquals(14.94f, saved.getTotal());
    }

    private com.renacer.renacer.app.coupons.models.CouponModel coupon(String code, int percent) {
        com.renacer.renacer.app.coupons.models.CouponModel c = new com.renacer.renacer.app.coupons.models.CouponModel();
        c.setCode(code);
        c.setPercent(percent);
        return c;
    }

    @Test
    void aplicaElCuponAlPrecioUnitarioDeCadaItem() {
        when(couponService.redeem("PROMO10")).thenReturn(coupon("PROMO10", 10));
        OrderDTO dto = order(item(enOferta, 2), item(ofertaVencida, 1));
        dto.setCouponCode("PROMO10");

        OrderModel saved = orderService.saveOrder(dto);

        assertEquals(4500f, saved.getOrderItems().get(0).getPrice());
        assertEquals(900f, saved.getOrderItems().get(1).getPrice());
        assertEquals(9900f, saved.getSubTotal());
        assertEquals(1485f, saved.getTax());
        assertEquals(11385f, saved.getTotal());
        assertEquals("PROMO10", saved.getCouponCode());
        assertEquals(10, saved.getDiscountPercent());
    }

    @Test
    void sinCuponNoSeToca() {
        OrderModel saved = orderService.saveOrder(order(item(enOferta, 1)));
        assertEquals(null, saved.getCouponCode());
        assertEquals(null, saved.getDiscountPercent());
        verify(couponService, never()).redeem(any());
    }

    @Test
    void cuponInvalidoCortaElPedido() {
        when(couponService.redeem("VIEJO")).thenThrow(new BadRequestException("El cupón no existe o ya no está vigente"));
        OrderDTO dto = order(item(enOferta, 1));
        dto.setCouponCode("VIEJO");

        assertThrows(BadRequestException.class, () -> orderService.saveOrder(dto));
        verify(orderRepository, never()).save(any());
    }

    @Test
    void elDescuentoRedondeaACentavos() {
        assertEquals(new java.math.BigDecimal("9.60"),
                OrderService.discountedUnitPrice(new java.math.BigDecimal("10.10"), 5));
        assertEquals(new java.math.BigDecimal("33.49"),
                OrderService.discountedUnitPrice(new java.math.BigDecimal("49.99"), 33));
        assertEquals(new java.math.BigDecimal("100.00"),
                OrderService.discountedUnitPrice(new java.math.BigDecimal("100.00"), 0));
    }
}
