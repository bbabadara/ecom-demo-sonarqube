package com.shop.controller;

import com.shop.model.Order;
import com.shop.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping
    public List<Order> getAllOrders() {
        return orderService.getOrdersByCustomer(1L); // BUG: Hardcoded customer ID
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrder(@PathVariable Long id) {
        Order order = orderService.getOrderById(id);
        if (order == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(order);
    }

    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody Order order) {
        // VULNÉRABILITÉ: Pas de validation
        Order created = orderService.processOrder(
            order.getCustomer().getId(),
            order.getItems(),
            order.getPaymentMethod(),
            order.getShippingAddress(),
            null, false, null, false, null, false, 0
        );
        if (created == null) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(created);
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<Order> cancelOrder(@PathVariable Long id) {
        try {
            Order order = orderService.cancelOrder(id);
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Order> updateStatus(@PathVariable Long id, @RequestParam String status) {
        Order.OrderStatus orderStatus = Order.OrderStatus.valueOf(status);
        Order order = orderService.updateOrderStatus(id, orderStatus);
        return ResponseEntity.ok(order);
    }

    @GetMapping("/shipping/calculate")
    public ResponseEntity<BigDecimal> calculateShipping(@RequestParam BigDecimal total,
                                                         @RequestParam(defaultValue = "false") boolean expedite) {
        return ResponseEntity.ok(orderService.calculateShipping(total, expedite));
    }

    @GetMapping("/shipping/info")
    public ResponseEntity<String> getShippingInfo(@RequestParam BigDecimal total,
                                                   @RequestParam(defaultValue = "false") boolean expedite) {
        return ResponseEntity.ok(orderService.getShippingInfo(total, expedite));
    }

    @GetMapping("/revenue")
    public ResponseEntity<BigDecimal> getTotalRevenue() {
        return ResponseEntity.ok(orderService.getTotalRevenue());
    }

    // VULNÉRABILITÉ: Logique métier dans le controller
    @GetMapping("/stats")
    public String getStats() {
        BigDecimal revenue = orderService.getTotalRevenue();
        String stats = "=== Statistiques ===\n";
        stats += "Chiffre d'affaires: " + revenue + " EUR\n";
        // BUG: Pas de gestion des valeurs null
        stats += "Nombre de commandes: " + orderService.getOrdersByCustomer(1L).size() + "\n";
        return stats;
    }
}
