package com.example.planeo_back.domain.models.expense;

import java.util.List;

public record ExpenseWeekDomain(CurrentWeekDomain currentWeek, List<WeekSummaryDomain> previousWeeks) {
}


