package com.smartspend.controller;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.Principal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.smartspend.dto.CategoryTotal;
import com.smartspend.service.DashboardService;

@Controller
public class HomeController {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final DashboardService dashboardService;

    @Autowired
    public HomeController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/")
    public String showDashboard(Model model, Principal principal) {
        String username = principal.getName();

        BigDecimal totalIncome = dashboardService.getTotalIncome(username);
        BigDecimal totalExpenses = dashboardService.getTotalExpenses(username);
        BigDecimal balance = totalIncome.subtract(totalExpenses);

        // Percentages (only possible when there is some income)
        BigDecimal savingsRate = BigDecimal.ZERO;
        BigDecimal spentPercent = BigDecimal.ZERO;
        if (totalIncome.signum() > 0) {
            savingsRate = balance.multiply(HUNDRED).divide(totalIncome, 1, RoundingMode.HALF_UP);
            spentPercent = totalExpenses.multiply(HUNDRED).divide(totalIncome, 1, RoundingMode.HALF_UP);
        }

        // Bars can only show 0 to 100
        BigDecimal savingsBar = savingsRate.max(BigDecimal.ZERO).min(HUNDRED);
        BigDecimal spentBar = spentPercent.min(HUNDRED);

        List<CategoryTotal> spending = dashboardService.getSpendingByCategory(username);
        List<String> chartLabels = new ArrayList<>();
        List<Double> chartValues = new ArrayList<>();
        for (CategoryTotal item : spending) {
            chartLabels.add(item.getCategoryName());
            chartValues.add(item.getTotal().doubleValue());
        }

        model.addAttribute("totalIncome", totalIncome);
        model.addAttribute("totalExpenses", totalExpenses);
        model.addAttribute("balance", balance);
        model.addAttribute("savingsRate", savingsRate);
        model.addAttribute("savingsBar", savingsBar);
        model.addAttribute("spentPercent", spentPercent);
        model.addAttribute("spentBar", spentBar);
        model.addAttribute("spending", spending);
        model.addAttribute("chartLabels", chartLabels);
        model.addAttribute("chartValues", chartValues);
        return "home";
    }
}