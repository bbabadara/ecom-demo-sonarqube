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
        // CORRIGÉ: Validation de l'email
        if (customer.getEmail() == null || customer.getEmail().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        if (customerRepository.existsByEmail(customer.getEmail())) {
            return ResponseEntity.badRequest().build();
        }
        Customer saved = customerRepository.save(customer);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/search")
    public List<Customer> searchCustomers(@RequestParam String name) {
        // CORRIGÉ: Utilise la méthode sécurisée
        return customerRepository.searchByNameSafe(name);
    }

    @GetMapping("/by-email")
    public ResponseEntity<Customer> getByEmail(@RequestParam String email) {
        // CORRIGÉ: Utilise la méthode sécurisée
        return customerRepository.findByEmailSafe(email)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
        customerRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
