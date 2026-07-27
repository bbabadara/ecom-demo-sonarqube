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

    @Query(value = "SELECT * FROM customer WHERE email = '" + "${email}" + "'", nativeQuery = true)
    Optional<Customer> findByEmailUnsafe(@Param("email") String email);

    @Query(value = "SELECT * FROM customer WHERE last_name LIKE '%" + "${name}" + "%'", nativeQuery = true)
    List<Customer> searchByNameUnsafe(@Param("name") String name);

    boolean existsByEmail(String email);
}
