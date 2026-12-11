package com.smartspend.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.smartspend.dto.CategoryTotal;
import com.smartspend.repository.ExpenseRepository;

@Service
public class DashboardService {

    private final IncomeService incomeService;
    private final ExpenseService expenseService;
    private final ExpenseRepository expenseRepository;

    @Autowired
    public DashboardService(IncomeService incomeService,
                            ExpenseService expenseService,
                            ExpenseRepository expenseRepository) {
        this.incomeService = incomeService;
        this.expenseService = expenseService;
        this.expenseRepository = expenseRepository;
    }

    public BigDecimal getTotalIncome(String username) {
        return incomeService.getTotalIncome(username);
    }

    public BigDecimal getTotalExpenses(String username) {
        return expenseService.getTotalExpenses(username);
    }

    public BigDecimal getBalance(String username) {
        return getTotalIncome(username).subtract(getTotalExpenses(username));
    }

    public List<CategoryTotal> getSpendingByCategory(String username) {
        List<CategoryTotal> totals = expenseRepository.findTotalsByCategory(username);
        BigDecimal allExpenses = getTotalExpenses(username);

        if (allExpenses.compareTo(BigDecimal.ZERO) == 0) {
            return totals;
        }

        for (CategoryTotal item : totals) {
            BigDecimal percentage = item.getTotal()
                    .multiply(BigDecimal.valueOf(100))
                    .divide(allExpenses, 1, RoundingMode.HALF_UP);
            item.setPercentage(percentage);
        }
        return totals;
    }
}