package com.smartspend.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.smartspend.exception.DuplicateCategoryException;
import com.smartspend.model.Category;
import com.smartspend.model.CategoryType;
import com.smartspend.repository.CategoryRepository;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserService userService;

    @Autowired
    public CategoryService(CategoryRepository categoryRepository, UserService userService) {
        this.categoryRepository = categoryRepository;
        this.userService = userService;
    }

    public List<Category> getAllCategories(String username) {
        return categoryRepository.findByUserUsernameOrderByNameAsc(username);
    }

    public List<Category> getCategoriesByType(String username, CategoryType type) {
        return categoryRepository.findByUserUsernameAndTypeOrderByNameAsc(username, type);
    }

    public Category saveCategory(Category category, String username) {
        String cleanName = category.getName().trim();

        if (categoryRepository.existsByNameAndUserUsername(cleanName, username)) {
            throw new DuplicateCategoryException("Category '" + cleanName + "' already exists");
        }

        category.setId(null);                                   // always a NEW row
        category.setName(cleanName);
        category.setUser(userService.getByUsername(username));  // the owner

        try {
            return categoryRepository.save(category);
        } catch (DataIntegrityViolationException ex) {
            // The database refused the row (duplicate name): show a friendly message instead
            throw new DuplicateCategoryException("Category '" + cleanName + "' already exists");
        }
    }

    public void deleteCategory(Long id, String username) {
        Category category = categoryRepository.findByIdAndUserUsername(id, username)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));
        categoryRepository.delete(category);
    }
}