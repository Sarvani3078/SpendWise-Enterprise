package com.spendwise.auth;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    public record EmployeeRequest(
            @NotBlank String username,
            @Size(min = 6, message = "must be at least 6 characters") String password,
            @NotBlank String fullName,
            @NotBlank @Email String email,
            @NotBlank String department,
            @NotBlank String designation,
            @NotBlank String role) {}

    private final EmployeeService service;

    public EmployeeController(EmployeeService service) {
        this.service = service;
    }

    private static void requireHr(String role) {
        if (!"HR".equals(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only HR can manage employees");
        }
    }

    @GetMapping
    public List<Employee> list(@RequestHeader(value = "X-User-Role", required = false) String role) {
        requireHr(role);
        return service.all();
    }

    @GetMapping("/me")
    public Employee me(@RequestHeader(value = "X-User-Id", required = false) String userId) {
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not logged in");
        }
        return service.get(Long.parseLong(userId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Employee create(@RequestHeader(value = "X-User-Role", required = false) String role,
                           @Valid @RequestBody EmployeeRequest r) {
        requireHr(role);
        if (r.password() == null || r.password().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password is required for a new employee");
        }
        return service.register(r.username().trim(), r.password(), r.fullName().trim(), r.email().trim(),
                r.department().trim(), r.designation().trim(), r.role());
    }

    @PutMapping("/{id}")
    public Employee update(@RequestHeader(value = "X-User-Role", required = false) String role,
                           @PathVariable Long id, @Valid @RequestBody EmployeeRequest r) {
        requireHr(role);
        return service.update(id, r.password(), r.fullName().trim(), r.email().trim(),
                r.department().trim(), r.designation().trim(), r.role());
    }

    @PatchMapping("/{id}/status")
    public Employee toggle(@RequestHeader(value = "X-User-Role", required = false) String role,
                           @RequestHeader(value = "X-User-Id", required = false) String userId,
                           @PathVariable Long id) {
        requireHr(role);
        return service.toggleActive(id, userId == null ? -1L : Long.parseLong(userId));
    }
}
