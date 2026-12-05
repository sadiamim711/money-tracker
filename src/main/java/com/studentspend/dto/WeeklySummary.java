package com.studentspend.dto;

import java.time.LocalDate;

import lombok.Getter;

@Getter
public class WeeklySummary {

    private final LocalDate start;
    private final LocalDate end;
    private final double goal;
    private final double spent;
    private final double remaining;
    private final double percentage;
    private final double overspent;
    private final boolean over;
    private final boolean goalConfigured;

    private WeeklySummary(LocalDate start, LocalDate end, double goal, double spent,
                          double remaining, double percentage, double overspent,
                          boolean over, boolean goalConfigured) {
        this.start = start;
        this.end = end;
        this.goal = goal;
        this.spent = spent;
        this.remaining = remaining;
        this.percentage = percentage;
        this.overspent = overspent;
        this.over = over;
        this.goalConfigured = goalConfigured;
    }

    public static WeeklySummary of(LocalDate start, LocalDate end, double goal, double spent) {
        double safeGoal = Math.max(0.0, goal);
        double safeSpent = Math.max(0.0, spent);
        boolean configured = safeGoal > 0.0;
        double percentage = configured ? (safeSpent / safeGoal) * 100.0 : 0.0;
        boolean over = configured && safeSpent > safeGoal;
        double remaining = configured ? safeGoal - safeSpent : 0.0;
        double overspent = over ? safeSpent - safeGoal : 0.0;

        return new WeeklySummary(start, end, safeGoal, safeSpent, remaining,
                percentage, overspent, over, configured);
    }

    public double getBarWidth() {
        if (!goalConfigured) {
            return 0.0;
        }
        return Math.min(percentage, 100.0);
    }

    /**
     * Tone is deliberately calculated server-side, so every view uses the same
     * safe/caution/danger thresholds.
     */
    public String getTone() {
        if (!goalConfigured) {
            return "neutral";
        }
        if (percentage >= 100.0) {
            return "danger";
        }
        if (percentage >= 70.0) {
            return "caution";
        }
        return "safe";
    }
}
