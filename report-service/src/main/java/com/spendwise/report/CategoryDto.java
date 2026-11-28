package com.spendwise.report;

import java.math.BigDecimal;

public record CategoryDto(Long id, String name, String description, BigDecimal monthlyBudget, boolean active) {}
