package com.library_management.services;

import com.library_management.controllers.LibraryNotFoundException;
import com.library_management.dtos.BorrowingDto;
import com.library_management.models.Book;
import com.library_management.models.Borrowing;
import com.library_management.models.BorrowingStatus;
import com.library_management.models.User;
import com.library_management.repositories.BookRepository;
import com.library_management.repositories.BorrowingRepository;
import com.library_management.repositories.UserRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class BorrowingService {

    @Autowired
    private BorrowingRepository borrowingRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private ModelMapper modelMapper;

    private void validateBorrowingRules(User user, Book book) {
        if (!book.isAvailable()) {
            throw new RuntimeException("Book is not available");
        }

        long activeBorrowings = borrowingRepository.countActiveBorrowingsByUser(user.getId());
        if (activeBorrowings >= 5) {
            throw new RuntimeException("User has reached maximum borrowing limit");
        }
    }

    public List<BorrowingDto> getAllBorrowings() {
        return borrowingRepository.findAll().stream()
                .map(borrowing -> modelMapper.map(borrowing, BorrowingDto.class))
                .collect(Collectors.toList());
    }

    public Optional<BorrowingDto> getBorrowingById(Long id) {
        return borrowingRepository.findById(id)
                .map(borrowing -> modelMapper.map(borrowing, BorrowingDto.class));
    }

    @Transactional
    public BorrowingDto borrowBook(Long userId, Long bookId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new LibraryNotFoundException("User", userId));

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new LibraryNotFoundException("Book", bookId));

        validateBorrowingRules(user, book);

        Borrowing borrowing = new Borrowing(user, book);
        book.borrowBook();

        Borrowing saved = borrowingRepository.save(borrowing);
        return modelMapper.map(saved, BorrowingDto.class);
    }


    public BorrowingDto returnBook(Long borrowingId) {
        Borrowing borrowing = borrowingRepository.findById(borrowingId)
                .orElseThrow(() -> new RuntimeException("Borrowing not found"));

        if (borrowing.getStatus() != BorrowingStatus.ACTIVE) {
            throw new RuntimeException("Book is already returned");
        }

        borrowing.returnBook();

        Book book = borrowing.getBook();
        book.returnBook();
        bookRepository.save(book);

        Borrowing savedBorrowing = borrowingRepository.save(borrowing);
        return modelMapper.map(savedBorrowing, BorrowingDto.class);
    }

    public List<BorrowingDto> getBorrowingsByUser(Long userId) {
        return borrowingRepository.findByUserId(userId).stream()
                .map(borrowing -> modelMapper.map(borrowing, BorrowingDto.class))
                .collect(Collectors.toList());
    }

    public List<BorrowingDto> getActiveBorrowings() {
        return borrowingRepository.findByStatus(BorrowingStatus.ACTIVE).stream()
                .map(borrowing -> modelMapper.map(borrowing, BorrowingDto.class))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BorrowingDto> getOverdueBorrowings() {
        LocalDate currentDate = LocalDate.now();
        return borrowingRepository.findOverdueBorrowings(currentDate)
                .stream()
                .map(borrowing -> modelMapper.map(borrowing, BorrowingDto.class))
                .collect(Collectors.toList());
    }

    public List<BorrowingDto> getBorrowingsByBook(Long bookId) {
        return borrowingRepository.findByBookId(bookId).stream()
                .map(borrowing -> modelMapper.map(borrowing, BorrowingDto.class))
                .collect(Collectors.toList());
    }

    public long getActiveBorrowingsCountByUser(Long userId) {
        return borrowingRepository.countActiveBorrowingsByUser(userId);
    }
}
