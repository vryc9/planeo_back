package com.example.planeo_back.web.dto.expense;

import com.example.planeo_back.web.dto.ExpenseDTO;
import com.example.planeo_back.web.dto.category.CategoryDTO;

import java.util.List;

public record ExpensesByCategoryDTO(CategoryDTO category, List<ExpenseDTO> expenses) {
}
