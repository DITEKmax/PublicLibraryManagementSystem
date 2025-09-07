package com.library_management.init;

import com.library_management.dtos.*;
import com.library_management.services.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private AuthorService authorService;

    @Autowired
    private BookService bookService;

    @Autowired
    private UserService userService;

    @Autowired
    private BorrowingService borrowingService;

    @Override
    public void run(String... args) throws Exception {
        try {
            initializeData();
        } catch (Exception e) {
            System.err.println("Error during data initialization: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void initializeData() {
        System.out.println("Initializing");

        CategoryDto fiction = categoryService.createCategory(
                new CategoryDto(null, "Fiction", "Fiction books and novels"));
        CategoryDto science = categoryService.createCategory(
                new CategoryDto(null, "Science", "Scientific and technical books"));
        CategoryDto history = categoryService.createCategory(
                new CategoryDto(null, "History", "Historical books and biographies"));

        System.out.println("Created categories. Fiction ID: " + fiction.getId());

        AuthorDto tolkien = authorService.createAuthor(createAuthor("J.R.R.", "Tolkien",
                "English author and philologist", LocalDate.of(1892, 1, 3)));
        AuthorDto orwell = authorService.createAuthor(createAuthor("George", "Orwell",
                "English novelist and journalist", LocalDate.of(1903, 6, 25)));
        AuthorDto hawking = authorService.createAuthor(createAuthor("Stephen", "Hawking",
                "English theoretical physicist", LocalDate.of(1942, 1, 8)));

        System.out.println("Created authors. ID: " + tolkien.getId());

        BookDto hobbitRequest = new BookDto();
        hobbitRequest.setTitle("The Hobbit");
        hobbitRequest.setIsbn("978-0-544-00341-5");
        hobbitRequest.setPublishedYear(1937);
        hobbitRequest.setTotalCopies(5);
        hobbitRequest.setAvailableCopies(5);
        hobbitRequest.setCategory(fiction);
        hobbitRequest.setAuthors(Set.of(tolkien));
        BookDto hobbit = bookService.createBook(hobbitRequest);

        System.out.println("Created Hobbit. Book ID: " + hobbit.getId());

        BookDto nineteenEightyFourRequest = new BookDto();
        nineteenEightyFourRequest.setTitle("1984");
        nineteenEightyFourRequest.setIsbn("978-0-452-28423-4");
        nineteenEightyFourRequest.setPublishedYear(1949);
        nineteenEightyFourRequest.setTotalCopies(3);
        nineteenEightyFourRequest.setAvailableCopies(3);
        nineteenEightyFourRequest.setCategory(fiction);
        nineteenEightyFourRequest.setAuthors(Set.of(orwell));
        BookDto nineteenEightyFour = bookService.createBook(nineteenEightyFourRequest);

        BookDto briefHistoryRequest = new BookDto();
        briefHistoryRequest.setTitle("A Brief History of Time");
        briefHistoryRequest.setIsbn("978-0-553-38016-3");
        briefHistoryRequest.setPublishedYear(1988);
        briefHistoryRequest.setTotalCopies(2);
        briefHistoryRequest.setAvailableCopies(2);
        briefHistoryRequest.setCategory(science);
        briefHistoryRequest.setAuthors(Set.of(hawking));
        BookDto briefHistory = bookService.createBook(briefHistoryRequest);

        UserDto john = userService.createUser(createUser("John", "Doe", "john.doe@mail.com", "+1234567890"));
        UserDto jane = userService.createUser(createUser("Jane", "Smith", "jane.smith@mail.com", "+1234567891"));
        UserDto bob = userService.createUser(createUser("Bob", "Johnson", "bob.johnson@mail.com", "+1234567892"));

        System.out.println("Created users. John ID: " + john.getId());

        if (john.getId() != null && hobbit.getId() != null) {
            borrowingService.borrowBook(john.getId(), hobbit.getId());
            System.out.println("John borrowed The Hobbit");
        }

        if (jane.getId() != null && nineteenEightyFour.getId() != null) {
            borrowingService.borrowBook(jane.getId(), nineteenEightyFour.getId());
            System.out.println("Jane borrowed 1984");
        }

        System.out.println("Initialization completed");

        System.out.println("=== Library Statistics ===");
        System.out.println("Categories: " + categoryService.getAllCategories().size());
        System.out.println("Authors: " + authorService.getAllAuthors().size());
        System.out.println("Books: " + bookService.getAllBooks().size());
        System.out.println("Users: " + userService.getAllUsers().size());
        System.out.println("Active borrowings: " + borrowingService.getActiveBorrowings().size());
    }

    private AuthorDto createAuthor(String firstName, String lastName, String biography, LocalDate birthDate) {
        AuthorDto author = new AuthorDto();
        author.setFirstName(firstName);
        author.setLastName(lastName);
        author.setBiography(biography);
        author.setBirthDate(birthDate);
        return author;
    }

    private UserDto createUser(String firstName, String lastName, String email, String phone) {
        UserDto user = new UserDto();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail(email);
        user.setPhoneNumber(phone);
        user.setRegistrationDate(LocalDate.now());
        return user;
    }
}