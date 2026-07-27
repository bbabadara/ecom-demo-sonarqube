package com.shop.controller;

import com.shop.model.Product;
import com.shop.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.bean.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @Test
    void getAllProducts_shouldReturnList() throws Exception {
        Product product = new Product("Test", "Desc", new BigDecimal("10.00"), 5, "Cat", "SKU");
        product.setId(1L);
        when(productService.getAllProducts()).thenReturn(List.of(product));

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Test"));
    }

    @Test
    void getProduct_existing_shouldReturn200() throws Exception {
        Product product = new Product("Test", "Desc", new BigDecimal("10.00"), 5, "Cat", "SKU");
        product.setId(1L);
        when(productService.getProductById(1L)).thenReturn(product);

        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test"));
    }

    @Test
    void getProduct_nonExisting_shouldReturn404() throws Exception {
        when(productService.getProductById(999L)).thenThrow(new IllegalArgumentException("Not found"));

        mockMvc.perform(get("/api/products/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void search_products_shouldReturnResults() throws Exception {
        Product product = new Product("Clavier", "Desc", new BigDecimal("50.00"), 10, "Acc", "KB");
        product.setId(1L);
        when(productService.searchProducts("clavier")).thenReturn(List.of(product));

        mockMvc.perform(get("/api/products/search").param("q", "clavier"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Clavier"));
    }
}
