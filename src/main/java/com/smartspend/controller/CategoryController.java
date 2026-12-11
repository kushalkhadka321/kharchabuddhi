package com.smartspend.controller;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.smartspend.exception.DuplicateCategoryException;
import com.smartspend.model.Category;
import com.smartspend.model.CategoryType;
import com.smartspend.service.CategoryService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;

    @Autowired
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public String showCategories(Model model, Principal principal) {
        model.addAttribute("category", new Category());
        loadPageData(model, principal.getName());
        return "categories";
    }

    @PostMapping("/add")
    public String addCategory(@Valid @ModelAttribute("category") Category category,
                              BindingResult bindingResult,
                              Model model,
                              RedirectAttributes redirectAttributes,
                              Principal principal) {

        String username = principal.getName();

        if (bindingResult.hasErrors()) {
            loadPageData(model, username);
            return "categories";
        }

        try {
            categoryService.saveCategory(category, username);
        } catch (DuplicateCategoryException ex) {
            bindingResult.rejectValue("name", "duplicate", ex.getMessage());
            loadPageData(model, username);
            return "categories";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Category added successfully");
        return "redirect:/categories";
    }

    @PostMapping("/delete/{id}")
    public String deleteCategory(@PathVariable Long id,
                                 RedirectAttributes redirectAttributes,
                                 Principal principal) {
        try {
            categoryService.deleteCategory(id, principal.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Category deleted");
        } catch (DataIntegrityViolationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Cannot delete this category because it is used by expenses or income");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/categories";
    }

    private void loadPageData(Model model, String username) {
        model.addAttribute("categories", categoryService.getAllCategories(username));
        model.addAttribute("types", CategoryType.values());
    }
}