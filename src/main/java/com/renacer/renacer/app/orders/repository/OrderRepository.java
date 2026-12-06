package com.renacer.renacer.app.orders.repository;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import com.renacer.renacer.app.orders.models.OrderModel;

public interface OrderRepository extends CrudRepository<OrderModel, UUID> {

    @Query("SELECT o FROM OrderModel o")
    Page<OrderModel> findAllOrdersPaginated(Pageable pageable);

    @Query("SELECT o FROM OrderModel o WHERE o.user.id = :userId")
    public Iterable<OrderModel> findOrdersByUser(@Param("userId") UUID userId);

    /**
     * Si el usuario compró el producto: un pedido suyo que lo incluya y que esté
     * pagado (Mercado Pago) o aprobado por un administrador (transferencia).
     */
    @Query("SELECT COUNT(i) > 0 FROM OrderItemsModel i WHERE i.order.user.id = :userId AND i.product.id = :productId"
            + " AND (i.order.isPaid = true OR i.order.isControlled = true)")
    boolean hasPurchased(@Param("userId") UUID userId, @Param("productId") UUID productId);
}
