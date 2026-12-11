package com.smartspend.service;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.smartspend.model.Category;
import com.smartspend.model.CategoryType;
import com.smartspend.model.Income;
import com.smartspend.repository.CategoryRepository;
import com.smartspend.repository.IncomeRepository;

@Service
public class IncomeService {

    private final IncomeRepository incomeRepository;
    private final CategoryRepository categoryRepository;
    private final UserService userService;

    @Autowired
    public IncomeService(IncomeRepository incomeRepository,
                         CategoryRepository categoryRepository,
                         UserService userService) {
        this.incomeRepository = incomeRepository;
        this.categoryRepository = categoryRepository;
        this.userService = userService;
    }

    public List<Income> getAllIncome(String username) {
        return incomeRepository.findByUserUsernameOrderByIncomeDateDescIdDesc(username);
    }

    // month == null means "no filter, show everything"
    public List<Income> getIncome(String username, YearMonth month) {
        if (month == null) {
            return getAllIncome(username);
        }
        return incomeRepository.findByUserUsernameAndIncomeDateBetweenOrderByIncomeDateDescIdDesc(
                username, month.atDay(1), month.atEndOfMonth());
    }

    public Income saveIncome(Income income, String username) {
        Long categoryId = income.getCategory().getId();
        Category category = categoryRepository.findByIdAndUserUsername(categoryId, username)
                .orElseThrow(() -> new IllegalArgumentException("Selected category does not exist"));

        if (category.getType() != CategoryType.INCOME) {
            throw new IllegalArgumentException("Please choose an income category");
        }

        income.setId(null);
        income.setCategory(category);
        income.setUser(userService.getByUsername(username));
        income.setDescription(income.getDescription().trim());
        return incomeRepository.save(income);
    }

    public void deleteIncome(Long id, String username) {
        Income income = incomeRepository.findByIdAndUserUsername(id, username)
                .orElseThrow(() -> new IllegalArgumentException("Income entry not found"));
        incomeRepository.delete(income);
    }

    // Total of ALL income (used by the dashboard)
    public BigDecimal getTotalIncome(String username) {
        return sumAmounts(incomeRepository.findByUserUsername(username));
    }

    // Total of any list of income entries (used by the filtered page)
    public BigDecimal sumAmounts(List<Income> incomeList) {
        BigDecimal total = BigDecimal.ZERO;
        for (Income income : incomeList) {
            total = total.add(income.getAmount());
        }
        return total;
    }
}