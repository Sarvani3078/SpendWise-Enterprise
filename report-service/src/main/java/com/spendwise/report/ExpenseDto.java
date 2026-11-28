package com.spendwise.report;

import java.math.BigDecimal;

/** The fields the report needs from an Expense Service record. */
public record ExpenseDto(Long id, Long employeeId, String employeeName, String department, String title,
                         BigDecimal amount, Long categoryId, String categoryName, String expenseDate, String status) {}
