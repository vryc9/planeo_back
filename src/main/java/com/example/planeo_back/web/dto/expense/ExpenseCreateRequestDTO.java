package com.example.planeo_back.web.dto.expense;

import com.example.planeo_back.domain.enums.ExpenseStatus;
import com.example.planeo_back.web.dto.category.CategoryDTO;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExpenseCreateRequestDTO(
        BigDecimal amount,
        CategoryDTO category,
        ExpenseStatus status,
        LocalDate date,
        String label,
        boolean recurring,
        Long accountId
){}
