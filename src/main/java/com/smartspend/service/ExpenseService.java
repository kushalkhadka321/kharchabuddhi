package com.smartspend.service;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.smartspend.model.Category;
import com.smartspend.model.CategoryType;
import com.smartspend.model.Expense;
import com.smartspend.repository.CategoryRepository;
import com.smartspend.repository.ExpenseRepository;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final CategoryRepository categoryRepository;
    private final UserService userService;

    @Autowired
    public ExpenseService(ExpenseRepository expenseRepository,
                          CategoryRepository categoryRepository,
                          UserService userService) {
        this.expenseRepository = expenseRepository;
        this.categoryRepository = categoryRepository;
        this.userService = userService;
    }

    public List<Expense> getAllExpenses(String username) {
        return expenseRepository.findByUserUsernameOrderByExpenseDateDescIdDesc(username);
    }

    // month == null means "no filter, show everything"
    public List<Expense> getExpenses(String username, YearMonth month) {
        if (month == null) {
            return getAllExpenses(username);
        }
        return expenseRepository.findByUserUsernameAndExpenseDateBetweenOrderByExpenseDateDescIdDesc(
                username, month.atDay(1), month.atEndOfMonth());
    }

    public Expense saveExpense(Expense expense, String username) {
        Long categoryId = expense.getCategory().getId();
        Category category = categoryRepository.findByIdAndUserUsername(categoryId, username)
                .orElseThrow(() -> new IllegalArgumentException("Selected category does not exist"));

        if (category.getType() != CategoryType.EXPENSE) {
            throw new IllegalArgumentException("Please choose an expense category");
        }

        expense.setId(null);                                   // always a NEW row
        expense.setCategory(category);
        expense.setUser(userService.getByUsername(username));  // the owner
        expense.setDescription(expense.getDescription().trim());
        return expenseRepository.save(expense);
    }

    public void deleteExpense(Long id, String username) {
        Expense expense = expenseRepository.findByIdAndUserUsername(id, username)
                .orElseThrow(() -> new IllegalArgumentException("Expense not found"));
        expenseRepository.delete(expense);
    }

    // Total of ALL expenses (used by the dashboard)
    public BigDecimal getTotalExpenses(String username) {
        return sumAmounts(expenseRepository.findByUserUsername(username));
    }

    // Total of any list of expenses (used by the filtered page)
    public BigDecimal sumAmounts(List<Expense> expenses) {
        BigDecimal total = BigDecimal.ZERO;
        for (Expense expense : expenses) {
            total = total.add(expense.getAmount());
        }
        return total;
    }
}