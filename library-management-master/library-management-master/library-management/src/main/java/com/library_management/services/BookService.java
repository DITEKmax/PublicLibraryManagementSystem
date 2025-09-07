package com.library_management.services;

import com.library_management.dtos.BookDto;
import com.library_management.models.Author;
import com.library_management.models.Book;
import com.library_management.models.Category;
import com.library_management.repositories.AuthorRepository;
import com.library_management.repositories.BookRepository;
import com.library_management.repositories.CategoryRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class BookService {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private AuthorRepository authorRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ModelMapper modelMapper;

    public List<BookDto> getAllBooks() {
        return bookRepository.findAll().stream()
                .map(book -> modelMapper.map(book, BookDto.class))
                .collect(Collectors.toList());
    }

    public Optional<BookDto> getBookById(Long id) {
        return bookRepository.findById(id)
                .map(book -> modelMapper.map(book, BookDto.class));
    }

    public BookDto createBook(BookDto bookDto) {
        Book book = modelMapper.map(bookDto, Book.class);

        if (bookDto.getCategory() != null && bookDto.getCategory().getId() != null) {
            Category category = categoryRepository.findById(bookDto.getCategory().getId())
                    .orElseThrow(() -> new RuntimeException("Category not found"));
            book.setCategory(category);
        }

        if (bookDto.getAuthors() != null && !bookDto.getAuthors().isEmpty()) {
            Set<Author> authors = bookDto.getAuthors().stream()
                    .map(authorDto -> {
                        if (authorDto.getId() != null) {
                            return authorRepository.findById(authorDto.getId())
                                    .orElseThrow(() -> new RuntimeException("Author not found"));
                        } else {
                            Author newAuthor = modelMapper.map(authorDto, Author.class);
                            return authorRepository.save(newAuthor);
                        }
                    })
                    .collect(Collectors.toSet());
            book.setAuthors(authors);
        }

        Book savedBook = bookRepository.save(book);
        return modelMapper.map(savedBook, BookDto.class);
    }

    public Optional<BookDto> updateBook(Long id, BookDto bookDto) {
        return bookRepository.findById(id)
                .map(existingBook -> {
                    existingBook.setTitle(bookDto.getTitle());
                    existingBook.setIsbn(bookDto.getIsbn());
                    existingBook.setPublishedYear(bookDto.getPublishedYear());
                    existingBook.setTotalCopies(bookDto.getTotalCopies());
                    existingBook.setAvailableCopies(bookDto.getAvailableCopies());

                    if (bookDto.getCategory() != null && bookDto.getCategory().getId() != null) {
                        Category category = categoryRepository.findById(bookDto.getCategory().getId())
                                .orElseThrow(() -> new RuntimeException("Category not found"));
                        existingBook.setCategory(category);
                    }

                    Book savedBook = bookRepository.save(existingBook);
                    return modelMapper.map(savedBook, BookDto.class);
                });
    }

    public boolean deleteBook(Long id) {
        if (bookRepository.existsById(id)) {
            bookRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public List<BookDto> searchBooksByTitle(String title) {
        return bookRepository.findByTitleContainingIgnoreCase(title).stream()
                .map(book -> modelMapper.map(book, BookDto.class))
                .collect(Collectors.toList());
    }

    public List<BookDto> getBooksByCategory(String categoryName) {
        return bookRepository.findByCategoryName(categoryName).stream()
                .map(book -> modelMapper.map(book, BookDto.class))
                .collect(Collectors.toList());
    }

    public List<BookDto> getBooksByAuthor(String firstName, String lastName) {
        return bookRepository.findBooksByAuthor(firstName, lastName).stream()
                .map(book -> modelMapper.map(book, BookDto.class))
                .collect(Collectors.toList());
    }

    public List<BookDto> getAvailableBooks() {
        return bookRepository.findAvailableBooks().stream()
                .map(book -> modelMapper.map(book, BookDto.class))
                .collect(Collectors.toList());
    }

    public Optional<BookDto> getBookByIsbn(String isbn) {
        return bookRepository.findByIsbn(isbn)
                .map(book -> modelMapper.map(book, BookDto.class));
    }

    public List<BookDto> getBooksByYearRange(Integer startYear, Integer endYear) {
        return bookRepository.findByPublishedYearBetween(startYear, endYear).stream()
                .map(book -> modelMapper.map(book, BookDto.class))
                .collect(Collectors.toList());
    }
}
