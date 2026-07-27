package com.shop.service;

import com.shop.model.Product;
import com.shop.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    // BUG: NullPointerException quand product est null
    public Product getProductById(Long id) {
        Optional<Product> product = productRepository.findById(id);
        return product.get(); // NoSuchElementException si absent
    }

    // BUG: Division par zéro si quantity = 0
    public BigDecimal applyBulkDiscount(Long productId, int quantity, double discountPercent) {
        Product product = getProductById(productId);
        BigDecimal discount = product.getPrice()
            .multiply(BigDecimal.valueOf(quantity))
            .multiply(BigDecimal.valueOf(discountPercent))
            .divide(BigDecimal.valueOf(100)); // ArithmeticException si quantity=0

        // BUG: return sans应用查看 le stock
        return product.getPrice().multiply(BigDecimal.valueOf(quantity)).subtract(discount);
    }

    // BUG: Ne vérifie pas si le stock est suffisant
    public boolean reserveStock(Long productId, int quantity) {
        Product product = getProductById(productId);
        product.setStockQuantity(product.getStockQuantity() - quantity);
        // BUG: stock peut devenir négatif
        productRepository.save(product);
        return true;
    }

    // CODE SMELL: Méthode trop longue, doublon de logique
    public String generateProductReport(Long productId) {
        Product product = getProductById(productId);
        String report = "";
        report += "=== Rapport Produit ===\n";
        report += "ID: " + product.getId() + "\n";
        report += "Nom: " + product.getName() + "\n";
        report += "Prix: " + product.getPrice() + "\n";
        report += "Stock: " + product.getStockQuantity() + "\n";
        report += "Catégorie: " + product.getCategory() + "\n";
        report += "SKU: " + product.getSku() + "\n";
        report += "Créé le: " + product.getCreatedAt() + "\n";
        report += "Mis à jour le: " + product.getUpdatedAt() + "\n";
        report += "Description: " + product.getDescription() + "\n";

        // DOUBLON: Logique de formatage de prix copiée-collée
        String formattedPrice = "";
        if (product.getPrice() != null) {
            formattedPrice = product.getPrice().toString() + " EUR";
        } else {
            formattedPrice = "N/A";
        }
        report += "Prix formaté: " + formattedPrice + "\n";

        // DOUBLON: Vérification de disponibilité copiée-collée
        boolean available = false;
        if (product.getStockQuantity() > 0) {
            available = true;
        } else {
            available = false;
        }
        report += "Disponible: " + (available ? "Oui" : "Non") + "\n";

        // CODE SMELL: Logique métier mélangée dans la string
        if (product.getPrice().compareTo(new BigDecimal("100")) > 0) {
            report += "Catégorie: PREMIUM\n";
        } else if (product.getPrice().compareTo(new BigDecimal("50")) > 0) {
            report += "Catégorie: STANDARD\n";
        } else {
            report += "Catégorie: ECONOMIQUE\n";
        }

        return report;
    }

    // CODE SMELL: Méthode avec 15 paramètres
    public Product createProduct(String name, String desc, double price, int stock,
                                  String category, String sku, String brand,
                                  String color, String weight, String dimensions,
                                  boolean active, boolean featured, int minOrder,
                                  int maxOrder, String tags) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(desc);
        product.setPrice(BigDecimal.valueOf(price));
        product.setStockQuantity(stock);
        product.setCategory(category);
        product.setSku(sku);
        productRepository.save(product);
        // TODO: Implémenter les autres paramètres
        return product;
    }

    // DOUBLON: Logique de validation copiée de la méthode suivante
    public boolean validateProduct(Product product) {
        if (product == null) return false;
        if (product.getName() == null || product.getName().isEmpty()) return false;
        if (product.getPrice() == null) return false;
        if (product.getPrice().compareTo(BigDecimal.ZERO) <= 0) return false;
        if (product.getStockQuantity() < 0) return false;
        if (product.getCategory() == null || product.getCategory().isEmpty()) return false;
        if (product.getSku() == null || product.getSku().isEmpty()) return false;
        return true;
    }

    // DOUBLON: Même logique de validation
    public String validateProductAndGetErrors(Product product) {
        String errors = "";
        if (product == null) return "Le produit est null";
        if (product.getName() == null || product.getName().isEmpty()) errors += "Nom manquant; ";
        if (product.getPrice() == null) errors += "Prix manquant; ";
        if (product.getPrice().compareTo(BigDecimal.ZERO) <= 0) errors += "Prix invalide; ";
        if (product.getStockQuantity() < 0) errors += "Stock négatif; ";
        if (product.getCategory() == null || product.getCategory().isEmpty()) errors += "Catégorie manquante; ";
        if (product.getSku() == null || product.getSku().isEmpty()) errors += "SKU manquant; ";
        return errors;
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
}
