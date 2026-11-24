package com.portfolio.finance.goal;

public enum GoalStatus {
    /** Target not reached yet and the deadline has not passed. */
    IN_PROGRESS,
    /** The account balance reached the target. */
    COMPLETED,
    /** The deadline passed and the target was not reached. */
    OVERDUE
}
