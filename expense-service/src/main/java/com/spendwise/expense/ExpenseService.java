package com.spendwise.expense;

import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;

@Service
public class ExpenseService {

    private final ExpenseRepository repo;
    private final CategoryClient categoryClient;

    public ExpenseService(ExpenseRepository repo, CategoryClient categoryClient) {
        this.repo = repo;
        this.categoryClient = categoryClient;
    }

    public Expense submit(CurrentUser user, String title, String description, BigDecimal amount,
                          Long categoryId, LocalDate expenseDate) {
        CategoryDto category;
        try {
            category = categoryClient.getCategory(categoryId);
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category does not exist");
        } catch (FeignException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Category service is unavailable, please try again shortly");
        }
        if (!category.active()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This category is no longer active");
        }
        Expense e = new Expense();
        e.setEmployeeId(user.id());
        e.setEmployeeName(user.fullName());
        e.setDepartment(user.department());
        e.setTitle(title);
        e.setDescription(description);
        e.setAmount(amount);
        e.setCategoryId(category.id());
        e.setCategoryName(category.name());
        e.setExpenseDate(expenseDate);
        e.setSubmittedAt(LocalDateTime.now());
        e.setStatus(ExpenseStatus.PENDING);
        return repo.save(e);
    }

    public List<Expense> mine(CurrentUser user, String month) {
        if (month == null || month.isBlank()) {
            return repo.findByEmployeeIdOrderByExpenseDateDescIdDesc(user.id());
        }
        YearMonth ym = parse(month);
        return repo.findByEmployeeIdAndExpenseDateBetweenOrderByExpenseDateDescIdDesc(user.id(), ym.atDay(1), ym.atEndOfMonth());
    }

    public List<Expense> all(String month, String status) {
        List<Expense> list;
        if (month == null || month.isBlank()) {
            list = repo.findAllByOrderByExpenseDateDescIdDesc();
        } else {
            YearMonth ym = parse(month);
            list = repo.findByExpenseDateBetweenOrderByExpenseDateDescIdDesc(ym.atDay(1), ym.atEndOfMonth());
        }
        if (status != null && !status.isBlank()) {
            list = list.stream().filter(e -> e.getStatus().name().equalsIgnoreCase(status)).toList();
        }
        return list;
    }

    public Expense review(Long id, CurrentUser reviewer, String decision, String comment) {
        Expense e = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Expense not found"));
        if (e.getEmployeeId().equals(reviewer.id())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot review your own expense");
        }
        if (e.getStatus() != ExpenseStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This expense has already been reviewed");
        }
        ExpenseStatus result;
        try {
            result = ExpenseStatus.valueOf(decision.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Decision must be APPROVED or REJECTED");
        }
        if (result == ExpenseStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Decision must be APPROVED or REJECTED");
        }
        if (result == ExpenseStatus.REJECTED && (comment == null || comment.isBlank())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A comment is required when rejecting an expense");
        }
        e.setStatus(result);
        e.setReviewedBy(reviewer.fullName());
        e.setReviewComment(comment);
        e.setReviewedAt(LocalDateTime.now());
        return repo.save(e);
    }

    public void deleteOwnPending(Long id, CurrentUser user) {
        Expense e = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Expense not found"));
        if (!e.getEmployeeId().equals(user.id())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only delete your own expenses");
        }
        if (e.getStatus() != ExpenseStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only pending expenses can be deleted");
        }
        repo.delete(e);
    }

    private static YearMonth parse(String month) {
        try {
            return YearMonth.parse(month);
        } catch (DateTimeParseException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Month must look like 2026-11");
        }
    }
}
