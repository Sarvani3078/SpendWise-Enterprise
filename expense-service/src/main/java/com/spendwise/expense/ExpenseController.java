package com.spendwise.expense;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    public record CreateExpenseRequest(
            @NotBlank String title,
            String description,
            @NotNull @DecimalMin(value = "1.0", message = "must be at least 1") BigDecimal amount,
            @NotNull Long categoryId,
            @NotNull @PastOrPresent(message = "cannot be in the future") LocalDate expenseDate) {}

    public record ReviewRequest(@NotBlank String decision, String comment) {}

    private final ExpenseService service;

    public ExpenseController(ExpenseService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Expense submit(HttpServletRequest request, @Valid @RequestBody CreateExpenseRequest r) {
        CurrentUser user = CurrentUser.from(request);
        return service.submit(user, r.title().trim(), r.description(), r.amount(), r.categoryId(), r.expenseDate());
    }

    @GetMapping("/my")
    public List<Expense> mine(HttpServletRequest request, @RequestParam(required = false) String month) {
        return service.mine(CurrentUser.from(request), month);
    }

    @GetMapping
    public List<Expense> all(HttpServletRequest request,
                             @RequestParam(required = false) String month,
                             @RequestParam(required = false) String status) {
        requireHr(CurrentUser.from(request));
        return service.all(month, status);
    }

    @PatchMapping("/{id}/review")
    public Expense review(HttpServletRequest request, @PathVariable Long id, @Valid @RequestBody ReviewRequest r) {
        CurrentUser user = CurrentUser.from(request);
        requireHr(user);
        return service.review(id, user, r.decision(), r.comment());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(HttpServletRequest request, @PathVariable Long id) {
        service.deleteOwnPending(id, CurrentUser.from(request));
    }

    private static void requireHr(CurrentUser user) {
        if (!user.isHr()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only HR can do this");
        }
    }
}
