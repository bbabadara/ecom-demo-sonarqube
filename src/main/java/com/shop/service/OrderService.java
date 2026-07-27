package com.shop.service;

import com.shop.model.*;
import com.shop.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    private static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("50");
    private static final BigDecimal STANDARD_SHIPPING = new BigDecimal("5.99");
    private static final BigDecimal EXPRESS_SHIPPING = new BigDecimal("9.99");
    private static final BigDecimal TAX_RATE = new BigDecimal("0.20");

    private final OrderRepository orderRepository;
    private final ProductService productService;
    private final PaymentService paymentService;
    private final NotificationService notificationService;

    public OrderService(OrderRepository orderRepository, ProductService productService,
                        PaymentService paymentService, NotificationService notificationService) {
        this.orderRepository = orderRepository;
        this.productService = productService;
        this.paymentService = paymentService;
        this.notificationService = notificationService;
    }

    @Transactional
    public Order processOrder(Long customerId, List<OrderItem> items, String paymentMethod,
                               String shippingAddress, String couponCode, boolean expedite,
                               String notes, boolean loyaltyPoints, int loyaltyPointsToUse) {
        validateOrderInput(customerId, items, paymentMethod, shippingAddress);

        Order order = createOrder(customerId, items, shippingAddress, paymentMethod, notes);
        calculateOrderTotals(order, items, couponCode, expedite, loyaltyPoints, loyaltyPointsToUse);

        order = orderRepository.save(order);
        decrementStock(items);
        processPayment(order);
        notificationService.sendOrderConfirmation(order);

        return order;
    }

    private void validateOrderInput(Long customerId, List<OrderItem> items,
                                     String paymentMethod, String shippingAddress) {
        if (customerId == null) {
            throw new IllegalArgumentException("L'identifiant client est obligatoire");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("La commande doit contenir au moins un article");
        }
        if (paymentMethod == null || paymentMethod.isBlank()) {
            throw new IllegalArgumentException("La méthode de paiement est obligatoire");
        }
        if (shippingAddress == null || shippingAddress.isBlank()) {
            throw new IllegalArgumentException("L'adresse de livraison est obligatoire");
        }
    }

    private Order createOrder(Long customerId, List<OrderItem> items,
                               String shippingAddress, String paymentMethod, String notes) {
        Order order = new Order();
        order.setShippingAddress(shippingAddress);
        order.setPaymentMethod(paymentMethod);
        order.setNotes(notes);
        order.setStatus(Order.OrderStatus.PENDING);

        for (OrderItem item : items) {
            if (item.getProduct() == null) {
                throw new IllegalArgumentException("Un article n'a pas de produit associé");
            }
            order.addItem(item);
        }
        return order;
    }

    private void calculateOrderTotals(Order order, List<OrderItem> items,
                                        String couponCode, boolean expedite,
                                        boolean loyaltyPoints, int loyaltyPointsToUse) {
        BigDecimal subtotal = calculateSubtotal(items);
        BigDecimal tax = subtotal.multiply(TAX_RATE);
        BigDecimal shipping = calculateShipping(subtotal, expedite);
        BigDecimal couponDiscount = applyCoupon(subtotal, couponCode);
        BigDecimal loyaltyDiscount = calculateLoyaltyDiscount(loyaltyPoints, loyaltyPointsToUse);

        BigDecimal total = subtotal.add(tax).add(shipping)
                .subtract(couponDiscount).subtract(loyaltyDiscount);

        order.setTotalAmount(total);
        order.setTaxAmount(tax);
        order.setShippingCost(shipping);
        order.setDiscountAmount(couponDiscount.add(loyaltyDiscount));
    }

    private BigDecimal calculateSubtotal(List<OrderItem> items) {
        return items.stream()
                .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal calculateShipping(BigDecimal subtotal, boolean expedite) {
        if (subtotal.compareTo(FREE_SHIPPING_THRESHOLD) >= 0) {
            return expedite ? EXPRESS_SHIPPING : BigDecimal.ZERO;
        }
        return expedite ? STANDARD_SHIPPING.multiply(new BigDecimal("2")) : STANDARD_SHIPPING;
    }

    private BigDecimal applyCoupon(BigDecimal subtotal, String couponCode) {
        if (couponCode == null || couponCode.isBlank()) {
            return BigDecimal.ZERO;
        }
        if (!couponCode.startsWith("DISCOUNT") || couponCode.length() <= 9) {
            throw new IllegalArgumentException("Code coupon invalide: " + couponCode);
        }
        try {
            double discount = Double.parseDouble(couponCode.substring(9));
            if (discount <= 0 || discount >= 100) {
                throw new IllegalArgumentException("Pourcentage de réduction invalide: " + discount);
            }
            return subtotal.multiply(BigDecimal.valueOf(discount))
                    .divide(BigDecimal.valueOf(100), 2, java.math.RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Format de code coupon invalide: " + couponCode);
        }
    }

    private BigDecimal calculateLoyaltyDiscount(boolean loyaltyPoints, int pointsToUse) {
        if (!loyaltyPoints || pointsToUse <= 0) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(pointsToUse).multiply(new BigDecimal("0.01"));
    }

    private void decrementStock(List<OrderItem> items) {
        for (OrderItem item : items) {
            productService.reserveStock(item.getProduct().getId(), item.getQuantity());
        }
    }

    private void processPayment(Order order) {
        paymentService.processPayment(order.getId(), order.getTotalAmount(), order.getPaymentMethod());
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
        if (order.getStatus() != Order.OrderStatus.PENDING &&
            order.getStatus() != Order.OrderStatus.CONFIRMED) {
            throw new IllegalStateException(
                "Impossible d'annuler une commande en statut: " + order.getStatus());
        }
        order.setStatus(Order.OrderStatus.CANCELLED);
        restoreStock(order);
        return orderRepository.save(order);
    }

    private void restoreStock(Order order) {
        for (OrderItem item : order.getItems()) {
            productService.releaseStock(item.getProduct().getId(), item.getQuantity());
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
