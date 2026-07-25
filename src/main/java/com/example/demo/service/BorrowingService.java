package com.example.demo.service;

import com.example.demo.entity.Book;
import com.example.demo.entity.Borrowing;
import com.example.demo.entity.Borrowing.BorrowStatus;
import com.example.demo.entity.User;
import com.example.demo.repository.BorrowingRepository;
import com.example.demo.repository.BookRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * BorrowingService - Business logic for book borrowing operations
 */
@Service
public class BorrowingService {

    @Autowired
    private BorrowingRepository borrowingRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookService bookService;

    /**
     * Get all borrowings
     */
    public List<Borrowing> getAllBorrowings() {
        return borrowingRepository.findAll();
    }

    /**
     * Get borrowing by ID
     */
    public Optional<Borrowing> getBorrowingById(Long id) {
        return borrowingRepository.findById(id);
    }

    /**
     * Get all borrowings for a user
     */
    public List<Borrowing> getBorrowingsByUser(Long userId) {
        return borrowingRepository.findByUserId(userId);
    }

    /**
     * Get currently borrowed books by user
     */
    public List<Borrowing> getBorrowedBooks(Long userId) {
        return borrowingRepository.findBorrowedByUser(userId);
    }

    /**
     * Get borrowing history for a user
     */
    public List<Borrowing> getBorrowingHistory(Long userId) {
        return borrowingRepository.findBorrowingHistory(userId);
    }

    /**
     * Get all overdue books
     */
    public List<Borrowing> getOverdueBooks() {
        return borrowingRepository.findOverdueBooks();
    }

    /**
     * Borrow a book
     */
    public Borrowing borrowBook(Long userId, Long bookId, Integer borrowingDaysCount) {
        // Validate user exists
        Optional<User> userOptional = userRepository.findById(userId);
        if (!userOptional.isPresent()) {
            throw new RuntimeException("User not found with id: " + userId);
        }

        // Validate book exists
        Optional<Book> bookOptional = bookRepository.findById(bookId);
        if (!bookOptional.isPresent()) {
            throw new RuntimeException("Book not found with id: " + bookId);
        }

        Book book = bookOptional.get();
        User user = userOptional.get();

        // Check if book is available
        if (!bookService.isBookAvailable(bookId)) {
            throw new RuntimeException("Book is not available for borrowing");
        }

        // Check if user already borrowed this book (not returned)
        List<Borrowing> activeBorrowings = borrowingRepository.findBorrowedByUser(userId);
        boolean alreadyBorrowed = activeBorrowings.stream()
                .anyMatch(b -> b.getBook().getId().equals(bookId));
        
        if (alreadyBorrowed) {
            throw new RuntimeException("You have already borrowed this book. Please return it first.");
        }

        // Set default borrowing period to 14 days if not specified
        if (borrowingDaysCount == null || borrowingDaysCount <= 0) {
            borrowingDaysCount = 14;
        }

        // Create borrowing record
        Borrowing borrowing = new Borrowing();
        borrowing.setUser(user);
        borrowing.setBook(book);
        borrowing.setBorrowDate(java.time.LocalDateTime.now());
        borrowing.setDueDate(LocalDate.now().plusDays(borrowingDaysCount));
        borrowing.setStatus(BorrowStatus.BORROWED);
        borrowing.setCreatedAt(java.time.LocalDateTime.now());
        borrowing.setUpdatedAt(java.time.LocalDateTime.now());

        // Save borrowing record
        Borrowing savedBorrowing = borrowingRepository.save(borrowing);

        // Decrease available copies of book
        bookService.decreaseAvailableCopies(bookId);

        return savedBorrowing;
    }

    /**
     * Return a borrowed book
     */
    public Borrowing returnBook(Long borrowingId) {
        Optional<Borrowing> optionalBorrowing = borrowingRepository.findById(borrowingId);
        
        if (!optionalBorrowing.isPresent()) {
            throw new RuntimeException("Borrowing record not found with id: " + borrowingId);
        }

        Borrowing borrowing = optionalBorrowing.get();

        // Check if book is already returned
        if (borrowing.getStatus().equals(BorrowStatus.RETURNED)) {
            throw new RuntimeException("This book has already been returned");
        }

        // Set return date
        borrowing.setReturnDate(LocalDate.now());
        borrowing.setUpdatedAt(java.time.LocalDateTime.now());
        
        // Update status
        if (borrowing.getReturnDate().isAfter(borrowing.getDueDate())) {
            borrowing.setStatus(BorrowStatus.OVERDUE);
        } else {
            borrowing.setStatus(BorrowStatus.RETURNED);
        }

        // Save updated borrowing record
        Borrowing returnedBorrowing = borrowingRepository.save(borrowing);

        // Increase available copies of book
        bookService.increaseAvailableCopies(borrowing.getBook().getId());

        return returnedBorrowing;
    }

    /**
     * Renew a borrowed book (extend due date)
     */
    public Borrowing renewBorrow(Long borrowingId, Integer extensionDays) {
        Optional<Borrowing> optionalBorrowing = borrowingRepository.findById(borrowingId);
        
        if (!optionalBorrowing.isPresent()) {
            throw new RuntimeException("Borrowing record not found with id: " + borrowingId);
        }

        Borrowing borrowing = optionalBorrowing.get();

        // Check if book is still borrowed
        if (!borrowing.getStatus().equals(BorrowStatus.BORROWED)) {
            throw new RuntimeException("Can only renew actively borrowed books");
        }

        // Set default extension to 7 days if not specified
        if (extensionDays == null || extensionDays <= 0) {
            extensionDays = 7;
        }

        // Extend due date
        borrowing.setDueDate(borrowing.getDueDate().plusDays(extensionDays));

        return borrowingRepository.save(borrowing);
    }

    /**
     * Get books borrowed by a specific user
     */
    public List<Borrowing> getBorrowingsByBook(Long bookId) {
        return borrowingRepository.findByBookId(bookId);
    }

    /**
     * Check if user can borrow book
     */
    public boolean canUserBorrowBook(Long userId, Long bookId) {
        if (!bookService.isBookAvailable(bookId)) {
            return false;
        }

        List<Borrowing> activeBorrowings = borrowingRepository.findBorrowedByUser(userId);
        return !activeBorrowings.stream()
                .anyMatch(b -> b.getBook().getId().equals(bookId));
    }

    /**
     * Get count of active borrowings for a user
     */
    public long getActiveBorrowingCount(Long userId) {
        return borrowingRepository.findBorrowedByUser(userId).size();
    }
}
