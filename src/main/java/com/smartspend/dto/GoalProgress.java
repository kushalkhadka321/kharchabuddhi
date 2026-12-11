package com.smartspend.dto;

import java.math.BigDecimal;

import com.smartspend.model.Goal;

// Everything the goals page needs to show one goal (calculated, not stored)
public class GoalProgress {

    private final Goal goal;
    private final BigDecimal progressPercent;
    private final BigDecimal remaining;
    private final long monthsLeft;
    private final BigDecimal monthlyNeeded;
    private final String status;

    public GoalProgress(Goal goal, BigDecimal progressPercent, BigDecimal remaining,
                        long monthsLeft, BigDecimal monthlyNeeded, String status) {
        this.goal = goal;
        this.progressPercent = progressPercent;
        this.remaining = remaining;
        this.monthsLeft = monthsLeft;
        this.monthlyNeeded = monthlyNeeded;
        this.status = status;
    }

    public Goal getGoal() {
        return goal;
    }

    public BigDecimal getProgressPercent() {
        return progressPercent;
    }

    public BigDecimal getRemaining() {
        return remaining;
    }

    public long getMonthsLeft() {
        return monthsLeft;
    }

    public BigDecimal getMonthlyNeeded() {
        return monthlyNeeded;
    }

    public String getStatus() {
        return status;
    }
}