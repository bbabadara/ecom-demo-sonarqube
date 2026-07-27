package com.shop.controller;

import com.shop.model.Customer;
import com.shop.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    @Autowired
    private CustomerRepository customerRepository;

    @GetMapping
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Customer> getCustomer(@PathVariable Long id) {
        return customerRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Customer> createCustomer(@RequestBody Customer customer) {
        // VULNÉRABILITÉ: Pas de validation de l'email
        // VULNÉRABILITÉ: Le mot de passe est stocké en clair
        Customer saved = customerRepository.save(customer);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/search")
    public List<Customer> searchCustomers(@RequestParam String name) {
        // VULNÉRABILITÉ: SQL Injection via la méthode unsafe
        return customerRepository.searchByNameUnsafe(name);
    }

    @GetMapping("/by-email")
    public ResponseEntity<Customer> getByEmail(@RequestParam String email) {
        // VULNÉRABILITÉ: SQL Injection
        return customerRepository.findByEmailUnsafe(email)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
        customerRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // VULNÉRABILITÉ: Endpoint non sécurisé qui retourne trop d'informations
    @GetMapping("/{id}/debug")
    public Customer getCustomerDebug(@PathVariable Long id) {
        // Retourne toutes les données y compris le hash du mot de passe
        return customerRepository.findById(id).orElse(null);
    }
}
