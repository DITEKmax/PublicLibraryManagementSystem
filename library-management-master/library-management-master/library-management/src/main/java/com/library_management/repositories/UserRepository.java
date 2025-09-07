package com.library_management.repositories;

import com.library_management.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    List<User> findByFirstNameContainingIgnoreCase(String firstName);

    List<User> findByLastNameContainingIgnoreCase(String lastName);

    List<User> findByRegistrationDateAfter(LocalDate date);

    @Query("SELECT u FROM User u JOIN u.borrowings b WHERE b.status = 'ACTIVE'")
    List<User> findUsersWithActiveBorrowings();

    @Query("SELECT u FROM User u WHERE SIZE(u.borrowings) > :minBorrowings")
    List<User> findUsersWithMoreThanBorrowings(@Param("minBorrowings") int minBorrowings);
}
