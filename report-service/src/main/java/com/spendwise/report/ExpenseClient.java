package com.spendwise.report;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/** Inter-service call: Report -> Expense. */
@FeignClient(name = "expense-service")
public interface ExpenseClient {

    /** All claims for a month (HR only - the caller's role header is forwarded). */
    @GetMapping("/api/expenses")
    List<ExpenseDto> all(@RequestParam("month") String month);

    /** Only the caller's own claims. */
    @GetMapping("/api/expenses/my")
    List<ExpenseDto> mine(@RequestParam("month") String month);
}
