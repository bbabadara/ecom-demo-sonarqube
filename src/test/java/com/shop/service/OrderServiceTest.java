package com.shop.service;

import com.shop.model.*;
import com.shop.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductService productService;

    @Mock
    private PaymentService paymentService;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private OrderService orderService;

    private Customer testCustomer;
    private Product testProduct;

    @BeforeEach
    void setUp() {
        testCustomer = new Customer("Jean", "Dupont", "jean@test.fr", "0612345678", "hash");
        testCustomer.setId(1L);

        testProduct = new Product("Test Product", "Description", new BigDecimal("25.00"), 100, "Cat", "SKU-001");
        testProduct.setId(1L);
    }

    @Test
    void processOrder_withValidData_shouldCreateOrder() {
        OrderItem item = new OrderItem(testProduct, 2, new BigDecimal("25.00"));
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> {
            Order o = i.getArgument(0);
            o.setId(1L);
            return o;
        });

        Order result = orderService.processOrder(
            1L, List.of(item), "credit_card", "123 Rue Test",
            null, false, null, false, 0
        );

        assertNotNull(result);
        assertEquals(Order.OrderStatus.PENDING, result.getStatus());
        verify(productService).reserveStock(1L, 2);
        verify(notificationService).sendOrderConfirmation(any());
    }

    @Test
    void processOrder_withNullCustomer_shouldThrow() {
        assertThrows(IllegalArgumentException.class, () ->
            orderService.processOrder(null, List.of(), "credit_card", "addr",
                null, false, null, false, 0));
    }

    @Test
    void processOrder_withEmptyItems_shouldThrow() {
        assertThrows(IllegalArgumentException.class, () ->
            orderService.processOrder(1L, List.of(), "credit_card", "addr",
                null, false, null, false, 0));
    }

    @Test
    void processOrder_withNullPaymentMethod_shouldThrow() {
        OrderItem item = new OrderItem(testProduct, 1, new BigDecimal("25.00"));
        assertThrows(IllegalArgumentException.class, () ->
            orderService.processOrder(1L, List.of(item), null, "addr",
                null, false, null, false, 0));
    }

    @Test
    void calculateShipping_belowThreshold_shouldChargeShipping() {
        BigDecimal subtotal = new BigDecimal("30.00");
        assertEquals(new BigDecimal("5.99"), orderService.calculateShipping(subtotal, false));
    }

    @Test
    void calculateShipping_aboveThreshold_shouldBeFree() {
        BigDecimal subtotal = new BigDecimal("60.00");
        assertEquals(BigDecimal.ZERO, orderService.calculateShipping(subtotal, false));
    }

    @Test
    void calculateShipping_expediteBelowThreshold_shouldDouble() {
        BigDecimal subtotal = new BigDecimal("30.00");
        assertEquals(new BigDecimal("11.98"), orderService.calculateShipping(subtotal, true));
    }

    @Test
    void calculateShipping_expediteAboveThreshold_shouldChargeExpress() {
        BigDecimal subtotal = new BigDecimal("60.00");
        assertEquals(new BigDecimal("9.99"), orderService.calculateShipping(subtotal, true));
    }

    @Test
    void cancelOrder_pendingOrder_shouldCancelAndRestoreStock() {
        Order order = new Order(testCustomer);
        order.setId(1L);
        order.setStatus(Order.OrderStatus.PENDING);
        OrderItem item = new OrderItem(testProduct, 3, new BigDecimal("25.00"));
        order.addItem(item);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        Order result = orderService.cancelOrder(1L);

        assertEquals(Order.OrderStatus.CANCELLED, result.getStatus());
        verify(productService).releaseStock(1L, 3);
    }

    @Test
    void cancelOrder_shippedOrder_shouldThrow() {
        Order order = new Order(testCustomer);
        order.setId(1L);
        order.setStatus(Order.OrderStatus.SHIPPED);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThrows(IllegalStateException.class, () -> orderService.cancelOrder(1L));
    }

    @Test
    void getOrderById_existingOrder_shouldReturn() {
        Order order = new Order(testCustomer);
        order.setId(1L);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        Order result = orderService.getOrderById(1L);
        assertNotNull(result);
    }

    @Test
    void getOrderById_nonExistingOrder_shouldThrow() {
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> orderService.getOrderById(999L));
    }
}
