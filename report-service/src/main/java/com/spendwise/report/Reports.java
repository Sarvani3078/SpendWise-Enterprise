package com.spendwise.report;

import java.math.BigDecimal;
import java.util.List;

/** Response shapes for the monthly reports. */
public final class Reports {

    private Reports() {}

    public record NameAmount(String name, BigDecimal amount) {}

    public record CategoryUsage(String category, BigDecimal budget, BigDecimal spent, BigDecimal percent, String status) {}

    public record CompanyReport(String scope, String month, BigDecimal approvedTotal, BigDecimal totalBudget,
                                BigDecimal remaining, long totalClaims, long pendingCount, BigDecimal pendingAmount,
                                long rejectedCount, List<CategoryUsage> byCategory,
                                List<NameAmount> byDepartment, List<NameAmount> topSpenders) {}

    public record PersonalReport(String scope, String month, BigDecimal approvedTotal, BigDecimal pendingAmount,
                                 long totalClaims, long approvedCount, long pendingCount, long rejectedCount,
                                 List<NameAmount> byCategory) {}
}
