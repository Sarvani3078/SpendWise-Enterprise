package com.spendwise.expense;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findAllByOrderByExpenseDateDescIdDesc();
    List<Expense> findByExpenseDateBetweenOrderByExpenseDateDescIdDesc(LocalDate from, LocalDate to);
    List<Expense> findByEmployeeIdOrderByExpenseDateDescIdDesc(Long employeeId);
    List<Expense> findByEmployeeIdAndExpenseDateBetweenOrderByExpenseDateDescIdDesc(Long employeeId, LocalDate from, LocalDate to);
}
