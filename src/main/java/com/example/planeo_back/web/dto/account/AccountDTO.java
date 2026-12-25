package com.example.planeo_back.web.dto.account;

import java.math.BigDecimal;

public record AccountDTO(Long id, String label, BigDecimal amount, String logo) {
}
