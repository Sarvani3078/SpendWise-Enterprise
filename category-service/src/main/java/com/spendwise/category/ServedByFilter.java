package com.spendwise.category;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/** Adds "X-Served-By: service:port" so the UI can show which instance answered (load-balancing proof). */
@Component
public class ServedByFilter extends OncePerRequestFilter {

    @Value("${spring.application.name}")
    private String app;

    @Value("${server.port}")
    private String port;

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        res.setHeader("X-Served-By", app + ":" + port);
        chain.doFilter(req, res);
    }
}
