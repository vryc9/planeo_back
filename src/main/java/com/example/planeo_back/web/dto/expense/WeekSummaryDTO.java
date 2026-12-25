package com.example.planeo_back.web.dto.expense;

import java.math.BigDecimal;
import java.time.LocalDate;

public record WeekSummaryDTO(LocalDate weekStart, LocalDate weekEnd, BigDecimal total, int expenseCount) {}
