package com.spendwise.auth;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Creates demo HR and employee accounts the first time the service starts. */
@Component
public class DataSeeder implements CommandLineRunner {

    private final EmployeeService service;
    private final EmployeeRepository repo;

    public DataSeeder(EmployeeService service, EmployeeRepository repo) {
        this.service = service;
        this.repo = repo;
    }

    @Override
    public void run(String... args) {
        if (repo.count() > 0) {
            return;
        }
        try {
            service.register("hr", "hr123", "Priya Sharma", "priya.sharma@spendwise.com", "Human Resources", "HR Manager", "HR");
            service.register("rahul", "hr123", "Rahul Verma", "rahul.verma@spendwise.com", "Human Resources", "HR Executive", "HR");
            service.register("ravi", "emp123", "Ravi Kumar", "ravi.kumar@spendwise.com", "Engineering", "Software Engineer", "EMPLOYEE");
            service.register("anita", "emp123", "Anita Reddy", "anita.reddy@spendwise.com", "Sales", "Sales Executive", "EMPLOYEE");
            service.register("karthik", "emp123", "Karthik Rao", "karthik.rao@spendwise.com", "Finance", "Accountant", "EMPLOYEE");
            service.register("meena", "emp123", "Meena Iyer", "meena.iyer@spendwise.com", "Marketing", "Marketing Analyst", "EMPLOYEE");
        } catch (RuntimeException ignored) {
            // another instance seeded at the same moment
        }
    }
}
