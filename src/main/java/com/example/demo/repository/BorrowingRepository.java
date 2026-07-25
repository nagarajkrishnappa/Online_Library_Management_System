package com.example.demo.repository;

import com.example.demo.entity.Borrowing;
import com.example.demo.entity.Borrowing.BorrowStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

/**
 * BorrowingRepository - Handles database operations for Borrowing entity
 * Provides methods to track book borrowing and returning
 */
@Repository
public interface BorrowingRepository extends JpaRepository<Borrowing, Long> {

    // Find borrowings by user ID
    List<Borrowing> findByUserId(Long userId);

    // Find borrowings by book ID
    List<Borrowing> findByBookId(Long bookId);

    // Find active borrowings (not returned)
    List<Borrowing> findByStatus(BorrowStatus status);

    // Find borrowed books by user (currently borrowed)
    @Query("SELECT b FROM Borrowing b WHERE b.user.id = :userId AND b.status = 'BORROWED'")
    List<Borrowing> findBorrowedByUser(@Param("userId") Long userId);

    // Find overdue books
    @Query("SELECT b FROM Borrowing b WHERE b.dueDate < CURDATE() AND b.status = 'BORROWED'")
    List<Borrowing> findOverdueBooks();

    // Find borrowing history for a user
    @Query("SELECT b FROM Borrowing b WHERE b.user.id = :userId ORDER BY b.borrowDate DESC")
    List<Borrowing> findBorrowingHistory(@Param("userId") Long userId);

    // Find borrowings due on a specific date or before
    List<Borrowing> findByDueDateBeforeAndStatus(LocalDate dueDate, BorrowStatus status);
}
