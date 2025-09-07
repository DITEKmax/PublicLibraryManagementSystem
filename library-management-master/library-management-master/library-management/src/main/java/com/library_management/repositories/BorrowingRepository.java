package com.library_management.repositories;

import com.library_management.models.Borrowing;
import com.library_management.models.BorrowingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BorrowingRepository extends JpaRepository<Borrowing, Long> {

    List<Borrowing> findByStatus(BorrowingStatus status);

    List<Borrowing> findByUserId(Long userId);

    List<Borrowing> findByBookId(Long bookId);

    List<Borrowing> findByUserIdAndStatus(Long userId, BorrowingStatus status);

    List<Borrowing> findByExpectedReturnDateBeforeAndStatus(LocalDate date, BorrowingStatus status);

    @Query("SELECT b FROM Borrowing b WHERE b.status = 'ACTIVE' AND b.expectedReturnDate < :currentDate")
    List<Borrowing> findOverdueBorrowings(@Param("currentDate") LocalDate currentDate);

    @Query("SELECT b FROM Borrowing b WHERE b.user.id = :userId AND b.book.id = :bookId AND b.status = 'ACTIVE'")
    List<Borrowing> findActiveBorrowingByUserAndBook(@Param("userId") Long userId, @Param("bookId") Long bookId);

    @Query("SELECT COUNT(b) FROM Borrowing b WHERE b.user.id = :userId AND b.status = 'ACTIVE'")
    long countActiveBorrowingsByUser(@Param("userId") Long userId);
}
