package com.example.planeo_back.web.dto.expense;

import com.example.planeo_back.web.dto.ExpenseDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record DayExpensesDTO(LocalDate date, BigDecimal total, List<ExpenseDTO> expenses) {}