package com.library_management.repositories;

import com.library_management.models.Author;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AuthorRepository extends JpaRepository<Author, Long> {

    List<Author> findByFirstNameContainingIgnoreCase(String firstName);

    List<Author> findByLastNameContainingIgnoreCase(String lastName);

    Optional<Author> findByFirstNameAndLastName(String firstName, String lastName);

    @Query("SELECT a FROM Author a JOIN a.books b WHERE b.title LIKE %:title%")
    List<Author> findAuthorsByBookTitle(@Param("title") String title);

    @Query("SELECT a FROM Author a WHERE SIZE(a.books) > :minBooks")
    List<Author> findAuthorsWithMoreThanBooks(@Param("minBooks") int minBooks);
}
