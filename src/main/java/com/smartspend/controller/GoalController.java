package com.smartspend.controller;

import java.math.BigDecimal;
import java.security.Principal;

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

import com.smartspend.model.Goal;
import com.smartspend.service.DashboardService;
import com.smartspend.service.GoalService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/goals")
public class GoalController {

    private final GoalService goalService;
    private final DashboardService dashboardService;

    @Autowired
    public GoalController(GoalService goalService, DashboardService dashboardService) {
        this.goalService = goalService;
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public String showGoals(Model model, Principal principal) {
        model.addAttribute("goal", new Goal());
        loadPageData(model, principal.getName());
        return "goals";
    }

    @PostMapping("/add")
    public String addGoal(@Valid @ModelAttribute("goal") Goal goal,
                          BindingResult bindingResult,
                          Model model,
                          RedirectAttributes redirectAttributes,
                          Principal principal) {

        String username = principal.getName();

        if (bindingResult.hasErrors()) {
            loadPageData(model, username);
            return "goals";
        }

        try {
            goalService.saveGoal(goal, username);
        } catch (IllegalArgumentException ex) {
            bindingResult.rejectValue("deadline", "invalid", ex.getMessage());
            loadPageData(model, username);
            return "goals";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Goal created");
        return "redirect:/goals";
    }

    @PostMapping("/{id}/save")
    public String addSavings(@PathVariable Long id,
                             @RequestParam BigDecimal amount,
                             RedirectAttributes redirectAttributes,
                             Principal principal) {
        try {
            goalService.addSavings(id, amount, principal.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Savings added");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/goals";
    }

    @PostMapping("/delete/{id}")
    public String deleteGoal(@PathVariable Long id,
                             RedirectAttributes redirectAttributes,
                             Principal principal) {
        try {
            goalService.deleteGoal(id, principal.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Goal deleted");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/goals";
    }

    private void loadPageData(Model model, String username) {
        model.addAttribute("goals", goalService.getAllGoalProgress(username));
        model.addAttribute("balance", dashboardService.getBalance(username));
    }
}