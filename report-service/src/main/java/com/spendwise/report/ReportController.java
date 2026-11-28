package com.spendwise.report;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService service;

    public ReportController(ReportService service) {
        this.service = service;
    }

    /** HR gets the company-wide budget reconciliation, everyone else gets their own summary. */
    @GetMapping("/monthly")
    public Object monthly(@RequestParam(required = false) String month,
                          @RequestHeader(value = "X-User-Role", required = false) String role) {
        if (role == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing user context - call through the API Gateway");
        }
        return service.monthly(role, month);
    }
}
