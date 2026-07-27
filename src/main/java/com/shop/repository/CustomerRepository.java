package com.shop.repository;

import com.shop.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByEmail(String email);

    List<Customer> findByLastNameContainingIgnoreCase(String lastName);

    // CORRIGÉ: SQL Injection résolué — utilise maintenant des paramètres liés
    @Query("SELECT c FROM Customer c WHERE c.email = :email")
    Optional<Customer> findByEmailSafe(@Param("email") String email);

    // CORRIGÉ: SQL Injection résolué
    @Query("SELECT c FROM Customer c WHERE LOWER(c.lastName) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Customer> searchByNameSafe(@Param("name") String name);

    boolean existsByEmail(String email);
}
