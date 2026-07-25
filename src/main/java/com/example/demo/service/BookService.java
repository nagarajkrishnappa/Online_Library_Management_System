package com.example.demo.service;

import com.example.demo.entity.Book;
import com.example.demo.entity.Category;
import com.example.demo.repository.BookRepository;
import com.example.demo.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

/**
 * BookService - Business logic for book operations
 */
@Service
public class BookService {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    /**
     * Get all books
     */
    public List<Book> getAllBooks() {
        return bookRepository.findByIsActiveTrue();
    }

    /**
     * Get book by ID
     */
    public Optional<Book> getBookById(Long id) {
        return bookRepository.findById(id);
    }

    /**
     * Get book by ISBN
     */
    public Optional<Book> getBookByIsbn(String isbn) {
        return bookRepository.findByIsbn(isbn);
    }

    /**
     * Search books by title
     */
    public List<Book> searchByTitle(String title) {
        return bookRepository.findByTitleContainingIgnoreCase(title);
    }

    /**
     * Search books by author
     */
    public List<Book> searchByAuthor(String author) {
        return bookRepository.findByAuthorContainingIgnoreCase(author);
    }

    /**
     * Get books by category
     */
    public List<Book> getBooksByCategory(Long categoryId) {
        return bookRepository.findByCategoryId(categoryId);
    }

    /**
     * Get available books (copies > 0)
     */
    public List<Book> getAvailableBooks() {
        return bookRepository.findAvailableBooks();
    }

    /**
     * Create new book
     */
    public Book createBook(Book book) {
        // Validate required fields
        if (book.getTitle() == null || book.getTitle().isEmpty()) {
            throw new IllegalArgumentException("Book title cannot be empty");
        }
        if (book.getAuthor() == null || book.getAuthor().isEmpty()) {
            throw new IllegalArgumentException("Author cannot be empty");
        }
        if (book.getIsbn() == null || book.getIsbn().isEmpty()) {
            throw new IllegalArgumentException("ISBN cannot be empty");
        }

        // Check if ISBN already exists
        if (bookRepository.findByIsbn(book.getIsbn()).isPresent()) {
            throw new IllegalArgumentException("Book with this ISBN already exists");
        }

        // Set default values if not provided
        if (book.getTotalCopies() == null || book.getTotalCopies() <= 0) {
            book.setTotalCopies(1);
        }
        if (book.getAvailableCopies() == null || book.getAvailableCopies() <= 0) {
            book.setAvailableCopies(book.getTotalCopies());
        }
        book.setIsActive(true);

        return bookRepository.save(book);
    }

    /**
     * Update existing book
     */
    public Book updateBook(Long id, Book bookDetails) {
        Optional<Book> optionalBook = bookRepository.findById(id);
        
        if (optionalBook.isPresent()) {
            Book book = optionalBook.get();
            
            if (bookDetails.getTitle() != null) {
                book.setTitle(bookDetails.getTitle());
            }
            if (bookDetails.getAuthor() != null) {
                book.setAuthor(bookDetails.getAuthor());
            }
            if (bookDetails.getPublisher() != null) {
                book.setPublisher(bookDetails.getPublisher());
            }
            if (bookDetails.getPublicationYear() != null) {
                book.setPublicationYear(bookDetails.getPublicationYear());
            }
            if (bookDetails.getDescription() != null) {
                book.setDescription(bookDetails.getDescription());
            }
            if (bookDetails.getCategory() != null) {
                book.setCategory(bookDetails.getCategory());
            }
            
            return bookRepository.save(book);
        }
        throw new RuntimeException("Book not found with id: " + id);
    }

    /**
     * Delete book (soft delete - set inactive)
     */
    public void deleteBook(Long id) {
        Optional<Book> optionalBook = bookRepository.findById(id);
        
        if (optionalBook.isPresent()) {
            Book book = optionalBook.get();
            book.setIsActive(false);
            bookRepository.save(book);
        } else {
            throw new RuntimeException("Book not found with id: " + id);
        }
    }

    /**
     * Update available copies when book is borrowed
     */
    public void decreaseAvailableCopies(Long bookId) {
        Optional<Book> optionalBook = bookRepository.findById(bookId);
        
        if (optionalBook.isPresent()) {
            Book book = optionalBook.get();
            if (book.getAvailableCopies() > 0) {
                book.setAvailableCopies(book.getAvailableCopies() - 1);
                bookRepository.save(book);
            } else {
                throw new RuntimeException("No copies available for this book");
            }
        } else {
            throw new RuntimeException("Book not found with id: " + bookId);
        }
    }

    /**
     * Update available copies when book is returned
     */
    public void increaseAvailableCopies(Long bookId) {
        Optional<Book> optionalBook = bookRepository.findById(bookId);
        
        if (optionalBook.isPresent()) {
            Book book = optionalBook.get();
            if (book.getAvailableCopies() < book.getTotalCopies()) {
                book.setAvailableCopies(book.getAvailableCopies() + 1);
                bookRepository.save(book);
            }
        } else {
            throw new RuntimeException("Book not found with id: " + bookId);
        }
    }

    /**
     * Check if book is available
     */
    public boolean isBookAvailable(Long bookId) {
        Optional<Book> optionalBook = bookRepository.findById(bookId);
        return optionalBook.isPresent() && optionalBook.get().getAvailableCopies() > 0;
    }
}
