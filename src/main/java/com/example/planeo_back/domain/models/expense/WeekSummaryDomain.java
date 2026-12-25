package com.example.planeo_back.domain.models.expense;

import java.math.BigDecimal;
import java.time.LocalDate;

public record WeekSummaryDomain(LocalDate weekStart, LocalDate weekEnd, BigDecimal total, int expenseCount){}
