package com.spendwise.expense;

import java.math.BigDecimal;

/** What the Category Service returns for a category. */
public record CategoryDto(Long id, String name, String description, BigDecimal monthlyBudget, boolean active) {}
