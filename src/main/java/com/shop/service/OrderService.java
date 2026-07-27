package com.shop.service;

import com.shop.model.*;
import com.shop.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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

    // COMPLEXITÉ COGNITIVE: 8 niveaux de nesting, 12 conditions
    // BUG: NullPointerException si customer est null
    public Order processOrder(Long customerId, List<OrderItem> items, String paymentMethod,
                               String shippingAddress, String couponCode, boolean isGift,
                               String giftMessage, boolean expedite, String notes,
                               boolean loyaltyPoints, int loyaltyPointsToUse) {

        // Niveau 1: Vérification customer
        if (customerId != null) {
            // Niveau 2: Vérification items
            if (items != null && !items.isEmpty()) {
                // Niveau 3: Vérification payment
                if (paymentMethod != null && !paymentMethod.isEmpty()) {
                    // Niveau 4: Vérification shipping
                    if (shippingAddress != null && !shippingAddress.isEmpty()) {
                        // Niveau 5: Logique coupon
                        if (couponCode != null && !couponCode.isEmpty()) {
                            if (couponCode.startsWith("DISCOUNT")) {
                                if (couponCode.length() > 10) {
                                    // Niveau 6: Logique de réduction
                                    double discount = Double.parseDouble(couponCode.substring(9));
                                    if (discount > 0 && discount < 100) {
                                        // Niveau 7: Vérification expédition
                                        if (expedite) {
                                            // Niveau 8: Points de fidélité
                                            if (loyaltyPoints && loyaltyPointsToUse > 0) {
                                                return processWithAllOptions(customerId, items, paymentMethod,
                                                    shippingAddress, discount, isGift, giftMessage,
                                                    true, notes, loyaltyPointsToUse);
                                            } else {
                                                return processWithAllOptions(customerId, items, paymentMethod,
                                                    shippingAddress, discount, isGift, giftMessage,
                                                    true, notes, 0);
                                            }
                                        } else {
                                            return processWithAllOptions(customerId, items, paymentMethod,
                                                shippingAddress, discount, isGift, giftMessage,
                                                false, notes, loyaltyPoints ? loyaltyPointsToUse : 0);
                                        }
                                    } else {
                                        // BUG: Pas de gestion d'erreur, retourne null
                                        return null;
                                    }
                                } else {
                                    return processWithAllOptions(customerId, items, paymentMethod,
                                        shippingAddress, 0, isGift, giftMessage,
                                        expedite, notes, 0);
                                }
                            } else {
                                // BUG: Exception non gérée
                                throw new RuntimeException("Code coupon invalide: " + couponCode);
                            }
                        } else {
                            return processWithAllOptions(customerId, items, paymentMethod,
                                shippingAddress, 0, isGift, giftMessage,
                                expedite, notes, loyaltyPoints ? loyaltyPointsToUse : 0);
                        }
                    } else {
                        return null; // BUG: retourne null au lieu de lever une exception
                    }
                } else {
                    return null;
                }
            } else {
                return null;
            }
        } else {
            return null; // BUG: customerId null, retourne null silencieusement
        }
    }

    // Méthode helper qui contient elle-même de la complexité
    private Order processWithAllOptions(Long customerId, List<OrderItem> items,
                                         String paymentMethod, String shippingAddress,
                                         double couponDiscount, boolean isGift,
                                         String giftMessage, boolean expedite,
                                         String notes, int loyaltyPointsToUse) {
        // BUG: Pas de gestion d'erreur pour le customer
        Order order = new Order();
        order.setShippingAddress(shippingAddress);
        order.setPaymentMethod(paymentMethod);
        order.setNotes(notes);
        order.setStatus(Order.OrderStatus.PENDING);

        // Calcul du total — BUG: ne prend pas en compte les discounts par ligne
        BigDecimal subtotal = BigDecimal.ZERO;
        for (OrderItem item : items) {
            // BUG: ne vérifie pas si le produit existe
            BigDecimal lineTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            subtotal = subtotal.add(lineTotal);
            order.addItem(item);
        }

        // Tax (20%)
        BigDecimal tax = subtotal.multiply(new BigDecimal("0.20"));

        // Livraison
        BigDecimal shipping = BigDecimal.ZERO;
        if (subtotal.compareTo(new BigDecimal("50")) < 0) {
            shipping = new BigDecimal("5.99");
            if (expedite) {
                shipping = shipping.multiply(new BigDecimal("2")); // Expédition express x2
            }
        } else {
            if (expedite) {
                shipping = new BigDecimal("9.99");
            }
        }

        // Coupon discount
        BigDecimal discount = subtotal.multiply(BigDecimal.valueOf(couponDiscount)).divide(new BigDecimal("100"));

        // Loyalty points
        BigDecimal loyaltyDiscount = BigDecimal.ZERO;
        if (loyaltyPointsToUse > 0) {
            loyaltyDiscount = BigDecimal.valueOf(loyaltyPointsToUse).multiply(new BigDecimal("0.01"));
        }

        // Total final
        BigDecimal total = subtotal.add(tax).add(shipping).subtract(discount).subtract(loyaltyDiscount);
        order.setTotalAmount(total);
        order.setTaxAmount(tax);
        order.setShippingCost(shipping);
        order.setDiscountAmount(discount.add(loyaltyDiscount));

        // Sauvegarder
        order = orderRepository.save(order);

        // Décrémenter le stock — BUG: pas de rollback si ça échoue
        for (OrderItem item : items) {
            productService.reserveStock(item.getProduct().getId(), item.getQuantity());
        }

        // Paiement — BUG: pas de vérification du succès du paiement
        paymentService.processPayment(order.getId(), total, paymentMethod);

        // Notification — BUG: pas de gestion d'erreur
        notificationService.sendOrderConfirmation(order);

        return order;
    }

    // CODE SMELL: Logique de calcul de livraison dupliquée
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

    // MÊME logique de calcul, dupliquée
    public String getShippingInfo(BigDecimal subtotal, boolean expedite) {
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

        String info = "Frais de livraison: " + shipping + " EUR";
        if (subtotal.compareTo(new BigDecimal("50")) >= 0 && !expedite) {
            info += " (Livraison gratuite !)";
        }
        return info;
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id).orElse(null); // BUG: retourne null
    }

    public List<Order> getOrdersByCustomer(Long customerId) {
        return orderRepository.findByCustomerId(customerId);
    }

    public Order cancelOrder(Long orderId) {
        Order order = getOrderById(orderId);
        if (order != null) {
            if (order.getStatus() == Order.OrderStatus.PENDING ||
                order.getStatus() == Order.OrderStatus.CONFIRMED) {
                order.setStatus(Order.OrderStatus.CANCELLED);
                // BUG: Ne remet pas le stock à jour
                return orderRepository.save(order);
            } else {
                // BUG: Exception non gérée proprement
                throw new RuntimeException("Impossible d'annuler une commande en statut: " + order.getStatus());
            }
        }
        return null;
    }

    public Order updateOrderStatus(Long orderId, Order.OrderStatus newStatus) {
        Order order = getOrderById(orderId);
        if (order != null) {
            order.setStatus(newStatus);
            if (newStatus == Order.OrderStatus.SHIPPED) {
                order.setShippedAt(LocalDateTime.now());
            } else if (newStatus == Order.OrderStatus.DELIVERED) {
                order.setDeliveredAt(LocalDateTime.now());
            }
            return orderRepository.save(order);
        }
        return null;
    }

    public List<Order> getOrdersInPeriod(LocalDateTime start, LocalDateTime end) {
        return orderRepository.findOrdersInPeriod(start, end);
    }

    public BigDecimal getTotalRevenue() {
        BigDecimal total = orderRepository.getTotalRevenue();
        return total != null ? total : BigDecimal.ZERO;
    }
}
