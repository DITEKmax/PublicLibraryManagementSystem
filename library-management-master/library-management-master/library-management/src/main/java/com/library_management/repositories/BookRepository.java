package com.library_management.repositories;

import com.library_management.models.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    Optional<Book> findByIsbn(String isbn);

    List<Book> findByTitleContainingIgnoreCase(String title);

    List<Book> findByCategoryName(String categoryName);

    List<Book> findByAvailableCopiesGreaterThan(int copies);

    List<Book> findByPublishedYear(Integer year);

    List<Book> findByPublishedYearBetween(Integer startYear, Integer endYear);

    @Query("SELECT b FROM Book b JOIN b.authors a WHERE a.firstName = :firstName AND a.lastName = :lastName")
    List<Book> findBooksByAuthor(@Param("firstName") String firstName, @Param("lastName") String lastName);

    @Query("SELECT b FROM Book b WHERE b.availableCopies > 0 ORDER BY b.title")
    List<Book> findAvailableBooks();

    @Query("SELECT b FROM Book b WHERE b.availableCopies = 0")
    List<Book> findUnavailableBooks();

    @Query("SELECT b FROM Book b JOIN b.authors a WHERE CONCAT(a.firstName, ' ', a.lastName) LIKE %:authorName%")
    List<Book> findBooksByAuthorNameContaining(@Param("authorName") String authorName);

    @Query("SELECT b FROM Book b JOIN b.authors a WHERE a.firstName LIKE %:name% OR a.lastName LIKE %:name%")
    List<Book> findBooksByAuthorName(@Param("name") String authorName);

    @Query("SELECT b FROM Book b WHERE b.publishedYear BETWEEN :startYear AND :endYear")
    List<Book> findBooksByYearRange(@Param("startYear") Integer startYear, @Param("endYear") Integer endYear);

    @Query("SELECT b FROM Book b JOIN b.borrowings br WHERE br.user.id = :userId AND br.status = 'ACTIVE'")
    List<Book> findActiveBooksByUser(@Param("userId") Long userId);

    @Query("SELECT COUNT(b) FROM Book b WHERE b.availableCopies > 0")
    Long countAvailableBooks();

    @Query("SELECT c.name, COUNT(b) FROM Book b JOIN b.category c GROUP BY c.name")
    List<Object[]> getBookCountByCategory();
}
