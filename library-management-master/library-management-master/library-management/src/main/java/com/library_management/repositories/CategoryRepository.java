package com.library_management.repositories;

import com.library_management.models.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    Optional<Category> findByName(String name);

    List<Category> findByNameContainingIgnoreCase(String name);

    @Query("SELECT c FROM Category c WHERE SIZE(c.books) > :minBooks")
    List<Category> findCategoriesWithMoreThanBooks(@Param("minBooks") int minBooks);

    @Query("SELECT c FROM Category c ORDER BY SIZE(c.books) DESC")
    List<Category> findCategoriesOrderByBookCount();
}
