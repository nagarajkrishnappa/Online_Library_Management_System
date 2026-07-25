package com.example.demo.repository;

import com.example.demo.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * BookRepository - Handles database operations for Book entity
 * Provides CRUD operations and custom query methods for searching books
 */
@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    // Find book by ISBN
    Optional<Book> findByIsbn(String isbn);

    // Find books by title (search functionality)
    List<Book> findByTitleContainingIgnoreCase(String title);

    // Find books by author (search functionality)
    List<Book> findByAuthorContainingIgnoreCase(String author);

    // Find books by category ID
    List<Book> findByCategoryId(Long categoryId);

    // Find available books (custom query)
    @Query("SELECT b FROM Book b WHERE b.availableCopies > 0 AND b.isActive = true")
    List<Book> findAvailableBooks();

    // Find all active books
    List<Book> findByIsActiveTrue();
}
