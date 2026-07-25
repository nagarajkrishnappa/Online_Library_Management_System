package com.example.demo.service;

import com.example.demo.entity.Category;
import com.example.demo.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

/**
 * CategoryService - Business logic for category operations
 */
@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    /**
     * Get all categories
     */
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    /**
     * Get category by ID
     */
    public Optional<Category> getCategoryById(Long id) {
        return categoryRepository.findById(id);
    }

    /**
     * Get category by name
     */
    public Category getCategoryByName(String name) {
        return categoryRepository.findByCategoryName(name);
    }

    /**
     * Create new category
     */
    public Category createCategory(Category category) {
        // Validate category name is not empty
        if (category.getCategoryName() == null || category.getCategoryName().isEmpty()) {
            throw new IllegalArgumentException("Category name cannot be empty");
        }
        return categoryRepository.save(category);
    }

    /**
     * Update existing category
     */
    public Category updateCategory(Long id, Category categoryDetails) {
        Optional<Category> optionalCategory = categoryRepository.findById(id);
        
        if (optionalCategory.isPresent()) {
            Category category = optionalCategory.get();
            if (categoryDetails.getCategoryName() != null) {
                category.setCategoryName(categoryDetails.getCategoryName());
            }
            if (categoryDetails.getDescription() != null) {
                category.setDescription(categoryDetails.getDescription());
            }
            return categoryRepository.save(category);
        }
        throw new RuntimeException("Category not found with id: " + id);
    }

    /**
     * Delete category
     */
    public void deleteCategory(Long id) {
        if (categoryRepository.existsById(id)) {
            categoryRepository.deleteById(id);
        } else {
            throw new RuntimeException("Category not found with id: " + id);
        }
    }

    /**
     * Check if category exists by name
     */
    public boolean categoryExists(String name) {
        return categoryRepository.findByCategoryName(name) != null;
    }
}
