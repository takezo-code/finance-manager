package com.portfolio.finance.goal.dto;

import com.portfolio.finance.goal.Goal;
import com.portfolio.finance.goal.GoalProgress;
import com.portfolio.finance.shared.dto.Reference;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * What the API returns for a goal. "progress" is calculated on every request, never stored:
 *
 * "progress": { "savedAmount": 10000.00, "remainingAmount": 5000.00, "percentage": 66,
 *               "daysLeft": 218, "monthlySavingNeeded": 625.00, "status": "IN_PROGRESS" }
 */
public record GoalResponse(
        Long id,
        String name,
        BigDecimal targetAmount,
        LocalDate deadline,
        Reference account,
        GoalProgress progress,
        Instant createdAt
) {

    public static GoalResponse from(Goal goal, GoalProgress progress) {
        return new GoalResponse(
                goal.getId(),
                goal.getName(),
                goal.getTargetAmount(),
                goal.getDeadline(),
                new Reference(goal.getAccount().getId(), goal.getAccount().getName()),
                progress,
                goal.getCreatedAt()
        );
    }
}
