package com.library_management.controllers;

import com.library_management.dtos.BorrowingDto;
import com.library_management.services.BorrowingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/borrowings")
public class BorrowingController {

    @Autowired
    private BorrowingService borrowingService;

    @GetMapping
    public ResponseEntity<List<BorrowingDto>> getAllBorrowings() {
        List<BorrowingDto> borrowings = borrowingService.getAllBorrowings();
        return ResponseEntity.ok(borrowings);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BorrowingDto> getBorrowingById(@PathVariable Long id) {
        return borrowingService.getBorrowingById(id)
                .map(borrowing -> ResponseEntity.ok(borrowing))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/borrow")
    public ResponseEntity<BorrowingDto> borrowBook(
            @RequestParam Long userId,
            @RequestParam Long bookId) {
        try {
            BorrowingDto borrowing = borrowingService.borrowBook(userId, bookId);
            return ResponseEntity.status(HttpStatus.CREATED).body(borrowing);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}/return")
    public ResponseEntity<BorrowingDto> returnBook(@PathVariable Long id) {
        try {
            BorrowingDto borrowing = borrowingService.returnBook(id);
            return ResponseEntity.ok(borrowing);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<BorrowingDto>> getBorrowingsByUser(@PathVariable Long userId) {
        List<BorrowingDto> borrowings = borrowingService.getBorrowingsByUser(userId);
        return ResponseEntity.ok(borrowings);
    }

    @GetMapping("/active")
    public ResponseEntity<List<BorrowingDto>> getActiveBorrowings() {
        List<BorrowingDto> borrowings = borrowingService.getActiveBorrowings();
        return ResponseEntity.ok(borrowings);
    }

    @GetMapping("/overdue")
    public ResponseEntity<List<BorrowingDto>> getOverdueBorrowings() {
        List<BorrowingDto> borrowings = borrowingService.getOverdueBorrowings();
        return ResponseEntity.ok(borrowings);
    }

    @GetMapping("/book/{bookId}")
    public ResponseEntity<List<BorrowingDto>> getBorrowingsByBook(@PathVariable Long bookId) {
        List<BorrowingDto> borrowings = borrowingService.getBorrowingsByBook(bookId);
        return ResponseEntity.ok(borrowings);
    }

    @GetMapping("/user/{userId}/active-count")
    public ResponseEntity<Long> getActiveBorrowingsCountByUser(@PathVariable Long userId) {
        long count = borrowingService.getActiveBorrowingsCountByUser(userId);
        return ResponseEntity.ok(count);
    }
}
