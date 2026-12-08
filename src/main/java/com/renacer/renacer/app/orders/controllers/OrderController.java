package com.renacer.renacer.app.orders.controllers;

import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.renacer.renacer.app.orders.models.DTOs.OrderDTO;
import com.renacer.renacer.app.orders.models.OrderModel;
import com.renacer.renacer.app.orders.models.OrderProofOfPaymentModel;
import com.renacer.renacer.app.orders.models.OrderStatus;
import com.renacer.renacer.app.orders.services.OrderService;
import com.renacer.renacer.configuration.security.CurrentUser;

import lombok.AllArgsConstructor;

@Controller
@RequestMapping("/api/orders")
@AllArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final CurrentUser currentUser;

    @GetMapping("/")
    public ResponseEntity<Iterable<OrderModel>> getOrders() {
        Iterable<OrderModel> orderList = orderService.findAllOrders();
        return new ResponseEntity<>(orderList, HttpStatus.OK);
    }

    @GetMapping("/paginated")
    public ResponseEntity<Iterable<OrderModel>> getPaginatedOrders(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String q,
            @PageableDefault(sort = "created_at", direction = Sort.Direction.DESC) Pageable pageable) {
        return new ResponseEntity<>(orderService.searchOrders(status, q, pageable), HttpStatus.OK);
    }

    /** Comprobantes de transferencia subidos para el pedido: su dueño o un administrador. */
    @GetMapping("/id/{id}/comprobantes")
    public ResponseEntity<java.util.List<OrderProofOfPaymentModel>> getProofsOfPayment(@PathVariable UUID id) {
        currentUser.checkOwnerOrAdmin(orderService.findOrderById(id).getUser().getId());
        return new ResponseEntity<>(orderService.findProofsOfPayment(id), HttpStatus.OK);
    }

    @GetMapping("/id/{id}")
    public ResponseEntity<OrderModel> getOrderById(@PathVariable UUID id) {
        OrderModel order = orderService.findOrderById(id);
        currentUser.checkOwnerOrAdmin(order.getUser().getId());
        return new ResponseEntity<>(order, HttpStatus.OK);
    }

    @GetMapping("/user/{id}")
    public ResponseEntity<Iterable<OrderModel>> getOrdersByUser(@PathVariable UUID id) {
        currentUser.checkOwnerOrAdmin(id);
        Iterable<OrderModel> orders = orderService.findOrdersByUser(id);

        return new ResponseEntity<>(orders, HttpStatus.OK);
    }

    @PostMapping("/")
    public ResponseEntity<OrderModel> postOrder(@RequestBody OrderDTO orderDTO) {
        // El pedido siempre queda a nombre de quien lo hace, no del id que venga en el cuerpo.
        orderDTO.setUser(currentUser.get().getId());
        OrderModel order = orderService.saveOrder(orderDTO);
        return new ResponseEntity<>(order, HttpStatus.CREATED);

    }

    @PostMapping("/comprobante")
    public ResponseEntity<OrderProofOfPaymentModel> postProofOfPayment(@RequestParam("comprobante") MultipartFile file,
            @RequestParam("orderId") UUID orderId) {
        currentUser.checkOwnerOrAdmin(orderService.findOrderById(orderId).getUser().getId());
        OrderProofOfPaymentModel proofOfPayment = orderService.saveProofOfPayment(file, orderId);
        return new ResponseEntity<>(proofOfPayment, HttpStatus.OK);
    }

    @PutMapping("/id/{id}/controlled/{estado}")
    public ResponseEntity<OrderModel> putOrderControlled(@PathVariable UUID id,
            @PathVariable boolean estado) {
        OrderModel orderUpdated = orderService.updateOrderControlled(id, estado);
        return new ResponseEntity<>(orderUpdated, HttpStatus.OK);
    }

    @PutMapping("/id/{id}/status/{status}")
    public ResponseEntity<OrderModel> putOrderStatus(@PathVariable UUID id, @PathVariable OrderStatus status) {
        return new ResponseEntity<>(orderService.updateOrderStatus(id, status), HttpStatus.OK);
    }

    /*
     * @PutMapping("/{id}")
     * public ResponseEntity<OrderModel> putOrder(@PathVariable UUID id,
     *
     * @RequestBody OrderModel userOrderModel) {
     * OrderModel order = orderService.updateOrder(id, userOrderModel);
     * return new ResponseEntity<>(order, HttpStatus.OK);s
     *
     * }
     */

    /*
     * @DeleteMapping("/user/{id}")
     *
     * public ResponseEntity<OrderModel> deleteOrderByUser(@PathVariable UUID id) {
     * orderService.deleteOrderByUser(id);
     * return ResponseEntity.ok().build();
     * }
     */

}
