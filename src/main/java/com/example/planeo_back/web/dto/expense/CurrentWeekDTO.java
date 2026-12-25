package com.example.planeo_back.web.dto.expense;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record CurrentWeekDTO(LocalDate weekStart, LocalDate weekEnd, BigDecimal total, int expenseCount,
                             List<BigDecimal> dailyTotals, List<DayExpensesDTO> days) {}
