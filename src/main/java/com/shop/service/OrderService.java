package com.shop.service;

import com.shop.model.*;
import com.shop.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductService productService;

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private NotificationService notificationService;

    // CORRIGÉ: Complexité réduite, validation propre
    @Transactional
    public Order processOrder(Long customerId, List<OrderItem> items, String paymentMethod,
                               String shippingAddress, String couponCode, boolean isGift,
                               String giftMessage, boolean expedite, String notes,
                               boolean loyaltyPoints, int loyaltyPointsToUse) {

        if (customerId == null) {
            throw new IllegalArgumentException("L'identifiant client est obligatoire");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("La commande doit contenir au moins un article");
        }
        if (paymentMethod == null || paymentMethod.isEmpty()) {
            throw new IllegalArgumentException("La méthode de paiement est obligatoire");
        }
        if (shippingAddress == null || shippingAddress.isEmpty()) {
            throw new IllegalArgumentException("L'adresse de livraison est obligatoire");
        }

        Order order = new Order();
        order.setShippingAddress(shippingAddress);
        order.setPaymentMethod(paymentMethod);
        order.setNotes(notes);
        order.setStatus(Order.OrderStatus.PENDING);

        // Calcul du subtotal
        BigDecimal subtotal = BigDecimal.ZERO;
        for (OrderItem item : items) {
            if (item.getProduct() == null) {
                throw new IllegalArgumentException("Un article n'a pas de produit associé");
            }
            BigDecimal lineTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            subtotal = subtotal.add(lineTotal);
            order.addItem(item);
        }

        // Tax (20%)
        BigDecimal tax = subtotal.multiply(new BigDecimal("0.20"));

        // Livraison
        BigDecimal shipping = calculateShipping(subtotal, expedite);

        // Coupon discount
        BigDecimal discount = BigDecimal.ZERO;
        if (couponCode != null && !couponCode.isEmpty()) {
            discount = applyCoupon(subtotal, couponCode);
        }

        // Loyalty points
        BigDecimal loyaltyDiscount = BigDecimal.ZERO;
        if (loyaltyPoints && loyaltyPointsToUse > 0) {
            loyaltyDiscount = BigDecimal.valueOf(loyaltyPointsToUse).multiply(new BigDecimal("0.01"));
        }

        // Total final
        BigDecimal total = subtotal.add(tax).add(shipping).subtract(discount).subtract(loyaltyDiscount);
        order.setTotalAmount(total);
        order.setTaxAmount(tax);
        order.setShippingCost(shipping);
        order.setDiscountAmount(discount.add(loyaltyDiscount));

        order = orderRepository.save(order);

        // Décrémenter le stock
        for (OrderItem item : items) {
            productService.reserveStock(item.getProduct().getId(), item.getQuantity());
        }

        // Paiement
        paymentService.processPayment(order.getId(), total, paymentMethod);

        // Notification
        notificationService.sendOrderConfirmation(order);

        return order;
    }

    private BigDecimal applyCoupon(BigDecimal subtotal, String couponCode) {
        if (!couponCode.startsWith("DISCOUNT") || couponCode.length() <= 9) {
            throw new IllegalArgumentException("Code coupon invalide");
        }
        try {
            double discount = Double.parseDouble(couponCode.substring(9));
            if (discount <= 0 || discount >= 100) {
                throw new IllegalArgumentException("Pourcentage de réduction invalide");
            }
            return subtotal.multiply(BigDecimal.valueOf(discount)).divide(BigDecimal.valueOf(100), 2, java.math.RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Format de code coupon invalide");
        }
    }

    public BigDecimal calculateShipping(BigDecimal subtotal, boolean expedite) {
        BigDecimal shipping = BigDecimal.ZERO;
        if (subtotal.compareTo(new BigDecimal("50")) < 0) {
            shipping = new BigDecimal("5.99");
            if (expedite) {
                shipping = shipping.multiply(new BigDecimal("2"));
            }
        } else {
            if (expedite) {
                shipping = new BigDecimal("9.99");
            }
        }
        return shipping;
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Commande non trouvée: " + id));
    }

    public List<Order> getOrdersByCustomer(Long customerId) {
        return orderRepository.findByCustomerId(customerId);
    }

    @Transactional
    public Order cancelOrder(Long orderId) {
        Order order = getOrderById(orderId);
        if (order.getStatus() == Order.OrderStatus.PENDING ||
            order.getStatus() == Order.OrderStatus.CONFIRMED) {
            order.setStatus(Order.OrderStatus.CANCELLED);
            // CORRIGÉ: Remet le stock à jour
            for (OrderItem item : order.getItems()) {
                Product product = item.getProduct();
                product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
            }
            return orderRepository.save(order);
        } else {
            throw new IllegalStateException("Impossible d'annuler une commande en statut: " + order.getStatus());
        }
    }

    public Order updateOrderStatus(Long orderId, Order.OrderStatus newStatus) {
        Order order = getOrderById(orderId);
        order.setStatus(newStatus);
        if (newStatus == Order.OrderStatus.SHIPPED) {
            order.setShippedAt(LocalDateTime.now());
        } else if (newStatus == Order.OrderStatus.DELIVERED) {
            order.setDeliveredAt(LocalDateTime.now());
        }
        return orderRepository.save(order);
    }

    public List<Order> getOrdersInPeriod(LocalDateTime start, LocalDateTime end) {
        return orderRepository.findOrdersInPeriod(start, end);
    }

    public BigDecimal getTotalRevenue() {
        BigDecimal total = orderRepository.getTotalRevenue();
        return total != null ? total : BigDecimal.ZERO;
    }
}
