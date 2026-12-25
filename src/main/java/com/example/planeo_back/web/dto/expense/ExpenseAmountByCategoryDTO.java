package com.example.planeo_back.web.dto.expense;

import com.example.planeo_back.web.dto.category.CategoryDTO;
import java.math.BigDecimal;

public record ExpenseAmountByCategoryDTO(CategoryDTO category, BigDecimal total) {
}
