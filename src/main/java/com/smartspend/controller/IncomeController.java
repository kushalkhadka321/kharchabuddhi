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
import com.smartspend.model.Income;
import com.smartspend.service.CategoryService;
import com.smartspend.service.IncomeService;
import com.smartspend.util.MonthUtil;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/income")
public class IncomeController {

    private final IncomeService incomeService;
    private final CategoryService categoryService;

    @Autowired
    public IncomeController(IncomeService incomeService, CategoryService categoryService) {
        this.incomeService = incomeService;
        this.categoryService = categoryService;
    }

    // Example: /income  or  /income?month=2026-12
    @GetMapping
    public String showIncome(@RequestParam(required = false) String month,
                             Model model,
                             Principal principal) {
        Income income = new Income();
        income.setCategory(new Category());
        income.setIncomeDate(LocalDate.now());
        model.addAttribute("income", income);

        loadPageData(model, principal.getName(), MonthUtil.parse(month));
        return "income";
    }

    @PostMapping("/add")
    public String addIncome(@Valid @ModelAttribute("income") Income income,
                            BindingResult bindingResult,
                            Model model,
                            RedirectAttributes redirectAttributes,
                            Principal principal) {

        String username = principal.getName();

        if (income.getCategory() == null) {
            income.setCategory(new Category());
        }
        if (income.getCategory().getId() == null) {
            bindingResult.rejectValue("category", "required", "Please select a category");
        }

        if (bindingResult.hasErrors()) {
            loadPageData(model, username, null);
            return "income";
        }

        try {
            incomeService.saveIncome(income, username);
        } catch (IllegalArgumentException ex) {
            bindingResult.rejectValue("category", "invalid", ex.getMessage());
            loadPageData(model, username, null);
            return "income";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Income added successfully");
        return "redirect:/income";
    }

    @PostMapping("/delete/{id}")
    public String deleteIncome(@PathVariable Long id,
                               RedirectAttributes redirectAttributes,
                               Principal principal) {
        try {
            incomeService.deleteIncome(id, principal.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Income deleted");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/income";
    }

    private void loadPageData(Model model, String username, YearMonth month) {
        List<Income> incomeList = incomeService.getIncome(username, month);
        model.addAttribute("incomeList", incomeList);
        model.addAttribute("total", incomeService.sumAmounts(incomeList));
        model.addAttribute("selectedMonth", month != null ? month.toString() : null);
        model.addAttribute("categories", categoryService.getCategoriesByType(username, CategoryType.INCOME));
    }
}