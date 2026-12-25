package com.example.planeo_back.web.dto.expense;

import java.util.List;

public record ExpenseWeekDTO(CurrentWeekDTO currentWeek, List<WeekSummaryDTO> previousWeeks) {}

