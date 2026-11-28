package com.spendwise.expense;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Demo claims so the dashboard has data on day one. Dates are relative to today,
 * so "this month" always has numbers. Employee ids match the Auth Service seed
 * (3=Ravi, 4=Anita, 5=Karthik, 6=Meena) and category ids match the Category Service seed.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final ExpenseRepository repo;

    public DataSeeder(ExpenseRepository repo) {
        this.repo = repo;
    }

    @Override
    public void run(String... args) {
        if (repo.count() > 0) {
            return;
        }
        LocalDate t = LocalDate.now();
        try {
            add(3L, "Ravi Kumar", "Engineering", "Flight to Bengaluru client site", 18500, 1L, "Travel", t.minusDays(3), ExpenseStatus.APPROVED, null);
            add(3L, "Ravi Kumar", "Engineering", "Team lunch after release", 3200, 2L, "Meals", t.minusDays(5), ExpenseStatus.APPROVED, null);
            add(3L, "Ravi Kumar", "Engineering", "Cloud certification course", 7500, 5L, "Training", t.minusDays(10), ExpenseStatus.APPROVED, null);
            add(3L, "Ravi Kumar", "Engineering", "Desk organiser (personal)", 1800, 6L, "Office Supplies", t.minusDays(8), ExpenseStatus.REJECTED, "Personal item, not claimable");
            add(4L, "Anita Reddy", "Sales", "Hotel - Mumbai sales summit", 24000, 3L, "Accommodation", t.minusDays(7), ExpenseStatus.APPROVED, null);
            add(4L, "Anita Reddy", "Sales", "Client dinner - Orion Corp", 6800, 7L, "Client Entertainment", t.minusDays(2), ExpenseStatus.PENDING, null);
            add(4L, "Anita Reddy", "Sales", "Flight to Delhi", 14200, 1L, "Travel", t.minusMonths(1), ExpenseStatus.APPROVED, null);
            add(5L, "Karthik Rao", "Finance", "Accounting software licence", 12000, 4L, "Software & Tools", t.minusDays(9), ExpenseStatus.APPROVED, null);
            add(5L, "Karthik Rao", "Finance", "GST filing workshop", 8500, 5L, "Training", t.minusDays(4), ExpenseStatus.PENDING, null);
            add(5L, "Karthik Rao", "Finance", "Printer cartridges", 2600, 6L, "Office Supplies", t.minusMonths(1), ExpenseStatus.APPROVED, null);
            add(6L, "Meena Iyer", "Marketing", "Design tool subscription", 9500, 4L, "Software & Tools", t.minusDays(6), ExpenseStatus.APPROVED, null);
            add(6L, "Meena Iyer", "Marketing", "Cab fares - product launch event", 2400, 1L, "Travel", t.minusDays(1), ExpenseStatus.PENDING, null);
            add(6L, "Meena Iyer", "Marketing", "Hotel - Chennai expo", 17500, 3L, "Accommodation", t.minusMonths(1).minusDays(2), ExpenseStatus.APPROVED, null);
        } catch (RuntimeException ignored) {
            // another instance seeded at the same moment
        }
    }

    private void add(Long empId, String name, String dept, String title, long amount, Long catId, String catName,
                     LocalDate date, ExpenseStatus status, String comment) {
        Expense e = new Expense();
        e.setEmployeeId(empId);
        e.setEmployeeName(name);
        e.setDepartment(dept);
        e.setTitle(title);
        e.setAmount(BigDecimal.valueOf(amount));
        e.setCategoryId(catId);
        e.setCategoryName(catName);
        e.setExpenseDate(date);
        e.setSubmittedAt(date.atTime(10, 30));
        e.setStatus(status);
        if (status != ExpenseStatus.PENDING) {
            e.setReviewedBy("Priya Sharma");
            e.setReviewComment(comment);
            e.setReviewedAt(LocalDateTime.of(date, java.time.LocalTime.of(16, 0)));
        }
        repo.save(e);
    }
}
