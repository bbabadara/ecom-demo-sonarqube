package com.shop.service;

import com.shop.model.Product;
import com.shop.repository.ProductRepository;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private Product testProduct;

    @BeforeEach
    void setUp() {
        testProduct = new Product("Clavier", "Clavier mécanique", new BigDecimal("79.99"), 50, "Accessoires", "KB-001");
        testProduct.setId(1L);
    }

    @Test
    void getProductById_existingProduct_shouldReturn() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        Product result = productService.getProductById(1L);
        assertEquals("Clavier", result.getName());
    }

    @Test
    void getProductById_nonExisting_shouldThrow() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> productService.getProductById(999L));
    }

    @Test
    void reserveStock_sufficientStock_shouldDecrement() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        boolean result = productService.reserveStock(1L, 10);

        assertTrue(result);
        assertEquals(40, testProduct.getStockQuantity());
    }

    @Test
    void reserveStock_insufficientStock_shouldThrow() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        assertThrows(IllegalArgumentException.class, () -> productService.reserveStock(1L, 100));
    }

    @Test
    void reserveStock_zeroQuantity_shouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> productService.reserveStock(1L, 0));
    }

    @Test
    void calculateBulkPrice_validInput_shouldCalculate() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        BigDecimal result = productService.calculateBulkPrice(1L, 10, new BigDecimal("10"));
        // 79.99 * 10 = 799.90, 10% discount = 79.99, total = 719.91
        assertEquals(new BigDecimal("719.91"), result);
    }

    @Test
    void calculateBulkPrice_zeroQuantity_shouldThrow() {
        assertThrows(IllegalArgumentException.class, () ->
            productService.calculateBulkPrice(1L, 0, new BigDecimal("10")));
    }

    @Test
    void releaseStock_shouldIncrementStock() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        productService.releaseStock(1L, 5);
        assertEquals(55, testProduct.getStockQuantity());
    }

    @Test
    void searchProducts_shouldDelegateToRepository() {
        when(productRepository.findByNameContainingIgnoreCase("clavier")).thenReturn(List.of(testProduct));
        List<Product> results = productService.searchProducts("clavier");
        assertEquals(1, results.size());
    }

    @Test
    void deleteProduct_shouldDelegateToRepository() {
        productService.deleteProduct(1L);
        verify(productRepository).deleteById(1L);
    }
}
