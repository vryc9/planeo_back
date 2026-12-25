package com.example.planeo_back.domain.models.expense;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record DayExpensesDomain(LocalDate date, BigDecimal total, List<ExpenseDomain> expenses) {}