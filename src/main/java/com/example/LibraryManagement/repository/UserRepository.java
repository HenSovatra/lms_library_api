package com.example.LibraryManagement.repository;


import com.example.LibraryManagement.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for User entity.
 * Extends JpaRepository to provide CRUD operations for User.
 * Spring Data JPA automatically provides implementations for these methods.
 */
@Repository // Marks this interface as a Spring repository
public interface UserRepository extends JpaRepository<User, Long> {
    // You can add custom query methods here if needed, e.g.:
    // Optional<User> findByUsername(String username);
}