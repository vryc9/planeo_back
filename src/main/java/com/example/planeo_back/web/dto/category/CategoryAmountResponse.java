package com.example.planeo_back.web.dto.category;

import java.math.BigDecimal;

public record CategoryAmountResponse(Long categoryId, String categoryName, String categoryIcon, BigDecimal total) {
}
