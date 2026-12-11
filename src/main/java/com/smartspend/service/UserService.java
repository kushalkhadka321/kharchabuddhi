package com.smartspend.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartspend.dto.RegistrationForm;
import com.smartspend.exception.DuplicateUsernameException;
import com.smartspend.model.Category;
import com.smartspend.model.CategoryType;
import com.smartspend.model.User;
import com.smartspend.repository.CategoryRepository;
import com.smartspend.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       CategoryRepository categoryRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Either the user AND the default categories are saved, or nothing is
    @Transactional
    public User register(RegistrationForm form) {
        String username = form.getUsername().trim().toLowerCase();

        if (userRepository.existsByUsername(username)) {
            throw new DuplicateUsernameException("Username '" + username + "' is already taken");
        }

        User user = new User();
        user.setFullName(form.getFullName().trim());
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(form.getPassword()));

        User savedUser = userRepository.save(user);
        createDefaultCategories(savedUser);
        return savedUser;
    }

    public User getByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("User not found: " + username));
    }

    private void createDefaultCategories(User owner) {
        String[] incomeNames = {"Salary", "Freelance"};
        String[] expenseNames = {"Food", "Rent", "Transport", "Shopping", "Bills"};

        for (String name : incomeNames) {
            saveCategory(name, CategoryType.INCOME, owner);
        }
        for (String name : expenseNames) {
            saveCategory(name, CategoryType.EXPENSE, owner);
        }
    }

    private void saveCategory(String name, CategoryType type, User owner) {
        Category category = new Category(name, type);
        category.setUser(owner);
        categoryRepository.save(category);
    }
}