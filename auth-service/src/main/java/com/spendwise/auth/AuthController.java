package com.spendwise.auth;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    public record LoginRequest(@NotBlank String username, @NotBlank String password) {}

    private final EmployeeService employees;
    private final JwtService jwt;

    public AuthController(EmployeeService employees, JwtService jwt) {
        this.employees = employees;
        this.jwt = jwt;
    }

    @PostMapping("/login")
    public Map<String, Object> login(@Valid @RequestBody LoginRequest req) {
        Employee e = employees.authenticate(req.username().trim(), req.password());
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("token", jwt.generate(e));
        out.put("userId", e.getId());
        out.put("username", e.getUsername());
        out.put("fullName", e.getFullName());
        out.put("role", e.getRole());
        out.put("department", e.getDepartment());
        out.put("designation", e.getDesignation());
        return out;
    }
}
