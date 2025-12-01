package org.example.dessert_shop_manager.repository;

import org.example.dessert_shop_manager.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    // Find customer by email
    Optional<Customer> findByEmail(String email);

    // Find customer by phone
    Optional<Customer> findByPhone(String phone);

    // Search customers by name
    List<Customer> findByNameContainingIgnoreCase(String name);
}