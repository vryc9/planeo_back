package com.example.planeo_back.web.dto.category;

import com.example.planeo_back.web.dto.expense.ExpenseAmountByCategoryDTO;

import java.time.YearMonth;
import java.util.List;

public record MonthlyCategoryBreakdownDTO(YearMonth month, List<ExpenseAmountByCategoryDTO> categories) {
}
