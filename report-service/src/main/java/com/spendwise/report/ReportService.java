package com.spendwise.report;

import com.spendwise.report.Reports.*;
import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Builds the monthly summaries. This is the end of the chain
 * Expense -> Category -> Report: it pulls claims from the Expense Service and
 * budgets from the Category Service and reconciles the two.
 */
@Service
public class ReportService {

    private final ExpenseClient expenseClient;
    private final CategoryClient categoryClient;

    public ReportService(ExpenseClient expenseClient, CategoryClient categoryClient) {
        this.expenseClient = expenseClient;
        this.categoryClient = categoryClient;
    }

    public Object monthly(String role, String month) {
        String m = (month == null || month.isBlank()) ? YearMonth.now().toString() : month;
        try {
            YearMonth.parse(m);
        } catch (DateTimeParseException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Month must look like 2026-11");
        }
        try {
            return "HR".equals(role) ? company(m) : personal(m);
        } catch (FeignException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "A dependent service is unavailable, please try again shortly");
        }
    }

    CompanyReport company(String month) {
        List<ExpenseDto> all = expenseClient.all(month);
        List<CategoryDto> categories = categoryClient.categories();

        List<ExpenseDto> approved = all.stream().filter(e -> "APPROVED".equals(e.status())).toList();
        List<ExpenseDto> pending = all.stream().filter(e -> "PENDING".equals(e.status())).toList();
        long rejected = all.stream().filter(e -> "REJECTED".equals(e.status())).count();

        BigDecimal approvedTotal = sum(approved);
        BigDecimal totalBudget = categories.stream().filter(CategoryDto::active)
                .map(CategoryDto::monthlyBudget).reduce(BigDecimal.ZERO, BigDecimal::add);

        List<CategoryUsage> usage = categories.stream().filter(CategoryDto::active).map(c -> {
            BigDecimal spent = sum(approved.stream().filter(e -> c.id().equals(e.categoryId())).toList());
            BigDecimal pct = c.monthlyBudget().signum() > 0
                    ? spent.multiply(BigDecimal.valueOf(100)).divide(c.monthlyBudget(), 1, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;
            return new CategoryUsage(c.name(), c.monthlyBudget(), spent, pct, status(pct));
        }).toList();

        return new CompanyReport("COMPANY", month, approvedTotal, totalBudget, totalBudget.subtract(approvedTotal),
                all.size(), pending.size(), sum(pending), rejected, usage,
                group(approved, ExpenseDto::department, 10), group(approved, ExpenseDto::employeeName, 5));
    }

    PersonalReport personal(String month) {
        List<ExpenseDto> mine = expenseClient.mine(month);
        List<ExpenseDto> approved = mine.stream().filter(e -> "APPROVED".equals(e.status())).toList();
        List<ExpenseDto> pending = mine.stream().filter(e -> "PENDING".equals(e.status())).toList();
        long rejected = mine.stream().filter(e -> "REJECTED".equals(e.status())).count();
        return new PersonalReport("PERSONAL", month, sum(approved), sum(pending), mine.size(),
                approved.size(), pending.size(), rejected, group(approved, ExpenseDto::categoryName, 10));
    }

    static String status(BigDecimal percent) {
        if (percent.compareTo(BigDecimal.valueOf(100)) > 0) return "EXCEEDED";
        if (percent.compareTo(BigDecimal.valueOf(80)) >= 0) return "WARNING";
        return "OK";
    }

    private static BigDecimal sum(List<ExpenseDto> list) {
        return list.stream().map(ExpenseDto::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static List<NameAmount> group(List<ExpenseDto> list, Function<ExpenseDto, String> key, int limit) {
        Map<String, BigDecimal> totals = list.stream().collect(
                Collectors.groupingBy(key, Collectors.reducing(BigDecimal.ZERO, ExpenseDto::amount, BigDecimal::add)));
        return totals.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue(Comparator.reverseOrder()))
                .limit(limit)
                .map(e -> new NameAmount(e.getKey(), e.getValue()))
                .toList();
    }
}
