package com.spendwise.category;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    public record CategoryRequest(
            @NotBlank String name,
            String description,
            @NotNull @DecimalMin(value = "0.0", message = "must not be negative") BigDecimal monthlyBudget) {}

    private final CategoryRepository repo;

    public CategoryController(CategoryRepository repo) {
        this.repo = repo;
    }

    private static void requireHr(String role) {
        if (!"HR".equals(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only HR can manage categories");
        }
    }

    @GetMapping
    public List<Category> list(@RequestParam(defaultValue = "false") boolean activeOnly) {
        List<Category> all = repo.findAll(Sort.by("name"));
        return activeOnly ? all.stream().filter(Category::isActive).toList() : all;
    }

    @GetMapping("/{id}")
    public Category get(@PathVariable Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Category create(@RequestHeader(value = "X-User-Role", required = false) String role,
                           @Valid @RequestBody CategoryRequest r) {
        requireHr(role);
        if (repo.existsByNameIgnoreCase(r.name().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Category already exists");
        }
        Category c = new Category();
        c.setName(r.name().trim());
        c.setDescription(r.description());
        c.setMonthlyBudget(r.monthlyBudget());
        c.setActive(true);
        return repo.save(c);
    }

    @PutMapping("/{id}")
    public Category update(@RequestHeader(value = "X-User-Role", required = false) String role,
                           @PathVariable Long id, @Valid @RequestBody CategoryRequest r) {
        requireHr(role);
        Category c = get(id);
        c.setName(r.name().trim());
        c.setDescription(r.description());
        c.setMonthlyBudget(r.monthlyBudget());
        return repo.save(c);
    }

    /** Activate / deactivate. Categories are never hard-deleted so old expenses keep their history. */
    @PatchMapping("/{id}/status")
    public Category toggle(@RequestHeader(value = "X-User-Role", required = false) String role,
                           @PathVariable Long id) {
        requireHr(role);
        Category c = get(id);
        c.setActive(!c.isActive());
        return repo.save(c);
    }
}
