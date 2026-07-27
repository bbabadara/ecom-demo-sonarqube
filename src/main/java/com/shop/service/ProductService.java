package com.shop.service;

import com.shop.model.Product;
import com.shop.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Produit non trouvé: " + id));
    }

    public BigDecimal calculateBulkPrice(Long productId, int quantity, BigDecimal discountPercent) {
        validatePositiveQuantity(quantity);
        validateNonNullDiscount(discountPercent);

        Product product = getProductById(productId);
        BigDecimal lineTotal = product.getPrice().multiply(BigDecimal.valueOf(quantity));
        BigDecimal discount = lineTotal.multiply(discountPercent)
                .divide(BigDecimal.valueOf(100), 2, java.math.RoundingMode.HALF_UP);
        return lineTotal.subtract(discount);
    }

    public boolean reserveStock(Long productId, int quantity) {
        validatePositiveQuantity(quantity);
        Product product = getProductById(productId);

        if (product.getStockQuantity() < quantity) {
            throw new IllegalArgumentException(
                String.format("Stock insuffisant pour '%s': demandé %d, disponible %d",
                    product.getName(), quantity, product.getStockQuantity()));
        }

        product.setStockQuantity(product.getStockQuantity() - quantity);
        productRepository.save(product);
        return true;
    }

    public void releaseStock(Long productId, int quantity) {
        validatePositiveQuantity(quantity);
        Product product = getProductById(productId);
        product.setStockQuantity(product.getStockQuantity() + quantity);
        productRepository.save(product);
    }

    public String generateProductReport(Long productId) {
        Product product = getProductById(productId);
        boolean available = product.getStockQuantity() > 0;
        String pricing = resolvePricingCategory(product.getPrice());

        return String.format(
            "=== Rapport Produit ===%n" +
            "ID: %d%nNom: %s%nPrix: %s EUR%nStock: %d%n" +
            "Catégorie: %s%nSKU: %s%nDisponible: %s%nPricing: %s%n" +
            "Créé le: %s%nMis à jour le: %s%nDescription: %s",
            product.getId(), product.getName(), product.getPrice(),
            product.getStockQuantity(), product.getCategory(), product.getSku(),
            available ? "Oui" : "Non", pricing,
            product.getCreatedAt(), product.getUpdatedAt(), product.getDescription()
        );
    }

    private String resolvePricingCategory(BigDecimal price) {
        if (price.compareTo(new BigDecimal("100")) > 0) return "PREMIUM";
        if (price.compareTo(new BigDecimal("50")) > 0) return "STANDARD";
        return "ECONOMIQUE";
    }

    public List<Product> searchProducts(String query) {
        return productRepository.findByNameContainingIgnoreCase(query);
    }

    public List<Product> getProductsByCategory(String category) {
        return productRepository.findByCategory(category);
    }

    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    private void validatePositiveQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("La quantité doit être positive, reçu: " + quantity);
        }
    }

    private void validateNonNullDiscount(BigDecimal discount) {
        if (discount == null || discount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("La réduction doit être positive");
        }
    }
}
