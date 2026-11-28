package com.spendwise.expense;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

/** The logged-in user, read from the headers the API Gateway adds after validating the JWT. */
public record CurrentUser(Long id, String username, String fullName, String role, String department) {

    public static CurrentUser from(HttpServletRequest r) {
        String id = r.getHeader("X-User-Id");
        if (id == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing user context - call through the API Gateway");
        }
        String name = r.getHeader("X-User-Fullname");
        return new CurrentUser(
                Long.parseLong(id),
                r.getHeader("X-User-Name"),
                name == null ? "" : URLDecoder.decode(name, StandardCharsets.UTF_8),
                r.getHeader("X-User-Role"),
                r.getHeader("X-User-Dept"));
    }

    public boolean isHr() {
        return "HR".equals(role);
    }
}
