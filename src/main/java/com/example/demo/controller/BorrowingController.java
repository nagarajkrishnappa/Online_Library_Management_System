package com.example.demo.controller;

import com.example.demo.entity.Borrowing;
import com.example.demo.service.BorrowingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;
import java.util.HashMap;
import java.util.Map;

/**
 * BorrowingController - REST API endpoints for book borrowing management
 * Base URL: /api/borrowings
 */
@RestController
@RequestMapping("/api/borrowings")
@CrossOrigin(origins = "*", maxAge = 3600)
public class BorrowingController {

    @Autowired
    private BorrowingService borrowingService;

    /**
     * GET /api/borrowings - Get all borrowings
     */
    @GetMapping
    public ResponseEntity<List<Borrowing>> getAllBorrowings() {
        try {
            List<Borrowing> borrowings = borrowingService.getAllBorrowings();
            return ResponseEntity.ok(borrowings);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * GET /api/borrowings/{id} - Get borrowing by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Borrowing> getBorrowingById(@PathVariable Long id) {
        try {
            Optional<Borrowing> borrowing = borrowingService.getBorrowingById(id);
            if (borrowing.isPresent()) {
                return ResponseEntity.ok(borrowing.get());
            }
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * POST /api/borrowings/borrow - Borrow a book
     * Request body: { "userId": 1, "bookId": 2, "borrowingDaysCount": 14 }
     */
    @PostMapping("/borrow")
    public ResponseEntity<Map<String, Object>> borrowBook(@RequestBody Map<String, Object> request) {
        try {
            Long userId = Long.valueOf(request.get("userId").toString());
            Long bookId = Long.valueOf(request.get("bookId").toString());
            Integer borrowingDaysCount = request.get("borrowingDaysCount") != null 
                ? Integer.valueOf(request.get("borrowingDaysCount").toString()) 
                : null;

            Borrowing borrowing = borrowingService.borrowBook(userId, bookId, borrowingDaysCount);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Book borrowed successfully");
            response.put("borrowing", borrowing);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Error borrowing book: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * PUT /api/borrowings/{id}/return - Return a borrowed book
     */
    @PutMapping("/{id}/return")
    public ResponseEntity<Map<String, Object>> returnBook(@PathVariable Long id) {
        try {
            Borrowing borrowing = borrowingService.returnBook(id);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Book returned successfully");
            response.put("borrowing", borrowing);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Error returning book");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * PUT /api/borrowings/{id}/renew - Renew a borrowed book
     * Request body: { "extensionDays": 7 }
     */
    @PutMapping("/{id}/renew")
    public ResponseEntity<Map<String, Object>> renewBorrow(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, Integer> request) {
        try {
            Integer extensionDays = request != null ? request.get("extensionDays") : null;
            Borrowing borrowing = borrowingService.renewBorrow(id, extensionDays);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Book renewed successfully");
            response.put("borrowing", borrowing);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Error renewing book");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * GET /api/borrowings/user/{userId} - Get all borrowings for a user
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Borrowing>> getBorrowingsByUser(@PathVariable Long userId) {
        try {
            List<Borrowing> borrowings = borrowingService.getBorrowingsByUser(userId);
            return ResponseEntity.ok(borrowings);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * GET /api/borrowings/user/{userId}/borrowed - Get currently borrowed books for user
     */
    @GetMapping("/user/{userId}/borrowed")
    public ResponseEntity<List<Borrowing>> getBorrowedBooks(@PathVariable Long userId) {
        try {
            List<Borrowing> borrowings = borrowingService.getBorrowedBooks(userId);
            return ResponseEntity.ok(borrowings);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * GET /api/borrowings/user/{userId}/history - Get borrowing history for user
     */
    @GetMapping("/user/{userId}/history")
    public ResponseEntity<List<Borrowing>> getBorrowingHistory(@PathVariable Long userId) {
        try {
            List<Borrowing> borrowings = borrowingService.getBorrowingHistory(userId);
            return ResponseEntity.ok(borrowings);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * GET /api/borrowings/overdue - Get all overdue books
     */
    @GetMapping("/overdue")
    public ResponseEntity<List<Borrowing>> getOverdueBooks() {
        try {
            List<Borrowing> borrowings = borrowingService.getOverdueBooks();
            return ResponseEntity.ok(borrowings);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * GET /api/borrowings/book/{bookId} - Get all borrowings for a book
     */
    @GetMapping("/book/{bookId}")
    public ResponseEntity<List<Borrowing>> getBorrowingsByBook(@PathVariable Long bookId) {
        try {
            List<Borrowing> borrowings = borrowingService.getBorrowingsByBook(bookId);
            return ResponseEntity.ok(borrowings);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * GET /api/borrowings/user/{userId}/book/{bookId}/can-borrow - Check if user can borrow book
     */
    @GetMapping("/user/{userId}/book/{bookId}/can-borrow")
    public ResponseEntity<Map<String, Object>> canUserBorrowBook(
            @PathVariable Long userId,
            @PathVariable Long bookId) {
        try {
            boolean canBorrow = borrowingService.canUserBorrowBook(userId, bookId);
            Map<String, Object> response = new HashMap<>();
            response.put("userId", userId);
            response.put("bookId", bookId);
            response.put("canBorrow", canBorrow);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * GET /api/borrowings/user/{userId}/count - Get active borrowing count for user
     */
    @GetMapping("/user/{userId}/count")
    public ResponseEntity<Map<String, Object>> getActiveBorrowingCount(@PathVariable Long userId) {
        try {
            long count = borrowingService.getActiveBorrowingCount(userId);
            Map<String, Object> response = new HashMap<>();
            response.put("userId", userId);
            response.put("activeBorrowingCount", count);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
