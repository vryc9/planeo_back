package com.example.planeo_back.domain.models.expense;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record CurrentWeekDomain(LocalDate weekStart, LocalDate weekEnd, BigDecimal total, int expenseCount,
                                List<BigDecimal> dailyTotals, List<DayExpensesDomain> days) {}
