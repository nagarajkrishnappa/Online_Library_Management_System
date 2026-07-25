package com.example.demo.repository;

import com.example.demo.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * CategoryRepository - Handles database operations for Category entity
 * Extends JpaRepository which provides basic CRUD operations
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    // Custom query methods
    Category findByCategoryName(String categoryName);
}
