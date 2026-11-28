package com.spendwise.report;

import com.spendwise.report.Reports.CategoryUsage;
import com.spendwise.report.Reports.CompanyReport;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock
    ExpenseClient expenseClient;
    @Mock
    CategoryClient categoryClient;

    private ExpenseDto expense(long id, String emp, String dept, String amount, long cat, String catName, String status) {
        return new ExpenseDto(id, 1L, emp, dept, "t", new BigDecimal(amount), cat, catName, "2026-11-10", status);
    }

    @Test
    void companyReportReconcilesSpendAgainstBudget() {
        when(categoryClient.categories()).thenReturn(List.of(
                new CategoryDto(1L, "Travel", "", new BigDecimal("1000"), true),
                new CategoryDto(2L, "Meals", "", new BigDecimal("1000"), true)));
        when(expenseClient.all("2026-11")).thenReturn(List.of(
                expense(1, "Ravi", "Engineering", "850", 1, "Travel", "APPROVED"),
                expense(2, "Anita", "Sales", "1200", 2, "Meals", "APPROVED"),
                expense(3, "Anita", "Sales", "500", 2, "Meals", "PENDING"),
                expense(4, "Ravi", "Engineering", "100", 1, "Travel", "REJECTED")));

        CompanyReport r = new ReportService(expenseClient, categoryClient).company("2026-11");

        assertEquals(new BigDecimal("2050"), r.approvedTotal());
        assertEquals(new BigDecimal("2000"), r.totalBudget());
        assertEquals(1, r.pendingCount());
        assertEquals(1, r.rejectedCount());
        assertEquals(4, r.totalClaims());
        CategoryUsage travel = r.byCategory().get(0);
        CategoryUsage meals = r.byCategory().get(1);
        assertEquals("WARNING", travel.status());
        assertEquals("EXCEEDED", meals.status());
        assertEquals("Sales", r.byDepartment().get(0).name());
    }

    @Test
    void statusThresholds() {
        assertEquals("OK", ReportService.status(new BigDecimal("79.9")));
        assertEquals("WARNING", ReportService.status(new BigDecimal("80")));
        assertEquals("WARNING", ReportService.status(new BigDecimal("100")));
        assertEquals("EXCEEDED", ReportService.status(new BigDecimal("100.1")));
    }
}
