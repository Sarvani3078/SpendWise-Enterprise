package com.spendwise.expense;

import feign.FeignException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExpenseServiceTest {

    @Mock
    ExpenseRepository repo;
    @Mock
    CategoryClient categoryClient;

    ExpenseService service;
    CurrentUser employee = new CurrentUser(3L, "ravi", "Ravi Kumar", "EMPLOYEE", "Engineering");
    CurrentUser hr = new CurrentUser(1L, "hr", "Priya Sharma", "HR", "Human Resources");

    @BeforeEach
    void setUp() {
        service = new ExpenseService(repo, categoryClient);
        lenient().when(repo.save(any(Expense.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void submittedExpenseStartsAsPendingWithCategoryName() {
        when(categoryClient.getCategory(1L)).thenReturn(new CategoryDto(1L, "Travel", "x", BigDecimal.TEN, true));

        Expense e = service.submit(employee, "Flight", "to client", new BigDecimal("5000"), 1L, LocalDate.now());

        assertEquals(ExpenseStatus.PENDING, e.getStatus());
        assertEquals("Travel", e.getCategoryName());
        assertEquals("Ravi Kumar", e.getEmployeeName());
        assertEquals("Engineering", e.getDepartment());
    }

    @Test
    void inactiveCategoryIsRejected() {
        when(categoryClient.getCategory(2L)).thenReturn(new CategoryDto(2L, "Meals", "x", BigDecimal.TEN, false));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.submit(employee, "Lunch", null, new BigDecimal("300"), 2L, LocalDate.now()));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void hrCannotApproveOwnExpense() {
        Expense own = new Expense();
        own.setEmployeeId(1L);
        own.setStatus(ExpenseStatus.PENDING);
        when(repo.findById(10L)).thenReturn(Optional.of(own));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.review(10L, hr, "APPROVED", null));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }

    @Test
    void rejectionNeedsAComment() {
        Expense e = new Expense();
        e.setEmployeeId(3L);
        e.setStatus(ExpenseStatus.PENDING);
        when(repo.findById(11L)).thenReturn(Optional.of(e));

        assertThrows(ResponseStatusException.class, () -> service.review(11L, hr, "REJECTED", " "));
    }

    @Test
    void approvalRecordsReviewer() {
        Expense e = new Expense();
        e.setEmployeeId(3L);
        e.setStatus(ExpenseStatus.PENDING);
        when(repo.findById(12L)).thenReturn(Optional.of(e));

        Expense out = service.review(12L, hr, "approved", "ok");

        assertEquals(ExpenseStatus.APPROVED, out.getStatus());
        assertEquals("Priya Sharma", out.getReviewedBy());
        assertNotNull(out.getReviewedAt());
    }
}
