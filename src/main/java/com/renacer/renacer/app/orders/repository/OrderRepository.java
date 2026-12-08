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

    /**
     * Listado del administrador con filtros. status: ALL, PENDING (ni pagado ni
     * aprobado) o SETTLED (pagado o aprobado). q busca en el id y en el nombre del
     * comprador; vacío no filtra.
     */
    @Query("SELECT o FROM OrderModel o LEFT JOIN o.orderAddress a WHERE "
            + "(:status = 'ALL' "
            + " OR (:status = 'PENDING' AND o.isPaid = false AND o.isControlled = false) "
            + " OR (:status = 'SETTLED' AND (o.isPaid = true OR o.isControlled = true))) "
            + "AND (:q = '' OR LOWER(CAST(o.id AS string)) LIKE CONCAT('%', :q, '%') "
            + " OR LOWER(CONCAT(COALESCE(a.nombre, ''), ' ', COALESCE(a.apellido, ''))) LIKE CONCAT('%', :q, '%'))")
    Page<OrderModel> searchOrders(@Param("status") String status, @Param("q") String q, Pageable pageable);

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
