package com.spendwise.auth;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository repo;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public EmployeeService(EmployeeRepository repo) {
        this.repo = repo;
    }

    public List<Employee> all() {
        return repo.findAll(Sort.by("id"));
    }

    public Employee get(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found"));
    }

    public Employee register(String username, String password, String fullName, String email,
                             String department, String designation, String role) {
        if (!List.of("HR", "EMPLOYEE").contains(role)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Role must be HR or EMPLOYEE");
        }
        if (repo.existsByUsername(username)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already exists");
        }
        if (repo.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }
        Employee e = new Employee();
        e.setUsername(username);
        e.setPasswordHash(encoder.encode(password));
        e.setFullName(fullName);
        e.setEmail(email);
        e.setDepartment(department);
        e.setDesignation(designation);
        e.setRole(role);
        e.setActive(true);
        e.setJoiningDate(LocalDate.now());
        e = repo.save(e);
        e.setEmployeeCode(String.format("EMP%03d", e.getId()));
        return repo.save(e);
    }

    public Employee update(Long id, String password, String fullName, String email,
                           String department, String designation, String role) {
        Employee e = get(id);
        if (!List.of("HR", "EMPLOYEE").contains(role)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Role must be HR or EMPLOYEE");
        }
        if (!e.getEmail().equalsIgnoreCase(email) && repo.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }
        e.setFullName(fullName);
        e.setEmail(email);
        e.setDepartment(department);
        e.setDesignation(designation);
        e.setRole(role);
        if (password != null && !password.isBlank()) {
            e.setPasswordHash(encoder.encode(password));
        }
        return repo.save(e);
    }

    public Employee toggleActive(Long id, Long actingUserId) {
        Employee e = get(id);
        if (e.getId().equals(actingUserId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You cannot deactivate your own account");
        }
        e.setActive(!e.isActive());
        return repo.save(e);
    }

    public Employee authenticate(String username, String password) {
        Employee e = repo.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password"));
        if (!e.isActive()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "This account has been deactivated");
        }
        if (!encoder.matches(password, e.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
        }
        return e;
    }
}
