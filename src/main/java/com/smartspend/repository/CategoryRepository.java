package com.smartspend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smartspend.model.Category;
import com.smartspend.model.CategoryType;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findByUserUsernameOrderByNameAsc(String username);

    List<Category> findByUserUsernameAndTypeOrderByNameAsc(String username, CategoryType type);

    // Finds a category only if it belongs to this user (blocks IDOR)
    Optional<Category> findByIdAndUserUsername(Long id, String username);

    boolean existsByNameAndUserUsername(String name, String username);
}