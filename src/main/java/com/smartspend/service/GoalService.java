package com.smartspend.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.smartspend.dto.GoalProgress;
import com.smartspend.model.Goal;
import com.smartspend.repository.GoalRepository;

@Service
public class GoalService {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final GoalRepository goalRepository;
    private final UserService userService;

    @Autowired
    public GoalService(GoalRepository goalRepository, UserService userService) {
        this.goalRepository = goalRepository;
        this.userService = userService;
    }

    public List<GoalProgress> getAllGoalProgress(String username) {
        List<GoalProgress> result = new ArrayList<>();
        for (Goal goal : goalRepository.findByUserUsernameOrderByDeadlineAsc(username)) {
            result.add(buildProgress(goal));
        }
        return result;
    }

    public Goal saveGoal(Goal goal, String username) {
        if (!goal.getDeadline().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Deadline must be a future date");
        }
        goal.setId(null);                                   // always a NEW row
        goal.setName(goal.getName().trim());
        goal.setSavedAmount(BigDecimal.ZERO);
        goal.setUser(userService.getByUsername(username));  // the owner
        return goalRepository.save(goal);
    }

    public void addSavings(Long goalId, BigDecimal amount, String username) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        if (amount.scale() > 2) {
            throw new IllegalArgumentException("Amount can have at most 2 decimal places");
        }

        Goal goal = goalRepository.findByIdAndUserUsername(goalId, username)
                .orElseThrow(() -> new IllegalArgumentException("Goal not found"));

        goal.setSavedAmount(goal.getSavedAmount().add(amount));
        goalRepository.save(goal);
    }

    public void deleteGoal(Long id, String username) {
        Goal goal = goalRepository.findByIdAndUserUsername(id, username)
                .orElseThrow(() -> new IllegalArgumentException("Goal not found"));
        goalRepository.delete(goal);
    }

    // The "smart planner" calculation
    private GoalProgress buildProgress(Goal goal) {
        BigDecimal target = goal.getTargetAmount();
        BigDecimal saved = goal.getSavedAmount();

        BigDecimal remaining = target.subtract(saved);
        if (remaining.signum() < 0) {
            remaining = BigDecimal.ZERO;
        }

        BigDecimal percent = saved.multiply(HUNDRED).divide(target, 1, RoundingMode.HALF_UP);
        if (percent.compareTo(HUNDRED) > 0) {
            percent = HUNDRED;
        }

        LocalDate today = LocalDate.now();
        long monthsLeft = 0;
        BigDecimal monthlyNeeded = BigDecimal.ZERO;
        String status;

        if (remaining.signum() == 0) {
            status = "Completed";
        } else if (goal.getDeadline().isBefore(today)) {
            status = "Overdue";
        } else {
            status = "In progress";
            monthsLeft = Math.max(1, ChronoUnit.MONTHS.between(today, goal.getDeadline()));
            monthlyNeeded = remaining.divide(BigDecimal.valueOf(monthsLeft), 2, RoundingMode.CEILING);
        }

        return new GoalProgress(goal, percent, remaining, monthsLeft, monthlyNeeded, status);
    }
}