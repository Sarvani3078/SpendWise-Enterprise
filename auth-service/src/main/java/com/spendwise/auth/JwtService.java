package com.spendwise.auth;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

/** Creates signed JWTs. The API Gateway validates them with the same secret. */
@Component
public class JwtService {

    private final Key key;
    private final long expiryMillis;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expiry-hours:8}") long expiryHours) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expiryMillis = expiryHours * 3_600_000L;
    }

    public String generate(Employee e) {
        Date now = new Date();
        return Jwts.builder()
                .setSubject(e.getUsername())
                .claim("uid", e.getId())
                .claim("name", e.getFullName())
                .claim("role", e.getRole())
                .claim("dept", e.getDepartment())
                .setIssuedAt(now)
                .setExpiration(new Date(now.getTime() + expiryMillis))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }
}
