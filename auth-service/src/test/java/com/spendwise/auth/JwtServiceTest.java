package com.spendwise.auth;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    private static final String SECRET = "unit-test-secret-key-that-is-long-enough-for-hs256";

    @Test
    void tokenContainsIdentityAndRole() {
        JwtService jwt = new JwtService(SECRET, 1);
        Employee e = new Employee();
        e.setId(7L);
        e.setUsername("priya");
        e.setFullName("Priya Sharma");
        e.setRole("HR");
        e.setDepartment("Human Resources");

        String token = jwt.generate(e);

        Claims c = Jwts.parserBuilder()
                .setSigningKey(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8)))
                .build().parseClaimsJws(token).getBody();
        assertEquals("priya", c.getSubject());
        assertEquals("HR", c.get("role"));
        assertEquals(7, ((Number) c.get("uid")).intValue());
        assertTrue(c.getExpiration().after(c.getIssuedAt()));
    }
}
