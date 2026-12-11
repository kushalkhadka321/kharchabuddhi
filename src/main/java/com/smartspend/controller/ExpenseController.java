package com.smartspend.controller;

import java.security.Principal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.smartspend.model.Category;
import com.smartspend.model.CategoryType;
import com.smartspend.model.Expense;
import com.smartspend.service.CategoryService;
import com.smartspend.service.ExpenseService;
import com.smartspend.util.MonthUtil;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;
    private final CategoryService categoryService;

    @Autowired
    public ExpenseController(ExpenseService expenseService, CategoryService categoryService) {
        this.expenseService = expenseService;
        this.categoryService = categoryService;
    }

    // Example: /expenses  or  /expenses?month=2026-12
    @GetMapping
    public String showExpenses(@RequestParam(required = false) String month,
                               Model model,
                               Principal principal) {
        Expense expense = new Expense();
        expense.setCategory(new Category());
        expense.setExpenseDate(LocalDate.now());
        model.addAttribute("expense", expense);

        loadPageData(model, principal.getName(), MonthUtil.parse(month));
        return "expenses";
    }

    @PostMapping("/add")
    public String addExpense(@Valid @ModelAttribute("expense") Expense expense,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes,
                             Principal principal) {

        String username = principal.getName();

        if (expense.getCategory() == null) {
            expense.setCategory(new Category());
        }
        if (expense.getCategory().getId() == null) {
            bindingResult.rejectValue("category", "required", "Please select a category");
        }

        if (bindingResult.hasErrors()) {
            loadPageData(model, username, null);
            return "expenses";
        }

        try {
            expenseService.saveExpense(expense, username);
        } catch (IllegalArgumentException ex) {
            bindingResult.rejectValue("category", "invalid", ex.getMessage());
            loadPageData(model, username, null);
            return "expenses";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Expense added successfully");
        return "redirect:/expenses";
    }

    @PostMapping("/delete/{id}")
    public String deleteExpense(@PathVariable Long id,
                                RedirectAttributes redirectAttributes,
                                Principal principal) {
        try {
            expenseService.deleteExpense(id, principal.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Expense deleted");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/expenses";
    }

    private void loadPageData(Model model, String username, YearMonth month) {
        List<Expense> expenses = expenseService.getExpenses(username, month);
        model.addAttribute("expenses", expenses);
        model.addAttribute("total", expenseService.sumAmounts(expenses));
        model.addAttribute("selectedMonth", month != null ? month.toString() : null);
        model.addAttribute("categories", categoryService.getCategoriesByType(username, CategoryType.EXPENSE));
    }
}