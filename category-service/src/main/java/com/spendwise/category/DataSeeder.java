package com.spendwise.category;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Seeds the standard corporate expense heads. Order matters: ids 1..7 are used by the expense demo data. */
@Component
public class DataSeeder implements CommandLineRunner {

    private final CategoryRepository repo;

    public DataSeeder(CategoryRepository repo) {
        this.repo = repo;
    }

    @Override
    public void run(String... args) {
        if (repo.count() > 0) {
            return;
        }
        try {
            add("Travel", "Flights, trains, cabs and fuel", 150000);
            add("Meals", "Team meals and working lunches", 60000);
            add("Accommodation", "Hotels and stays on business trips", 120000);
            add("Software & Tools", "Licences, subscriptions and tools", 100000);
            add("Training", "Courses, certifications and workshops", 80000);
            add("Office Supplies", "Stationery and small equipment", 30000);
            add("Client Entertainment", "Client meetings, dinners and events", 50000);
        } catch (RuntimeException ignored) {
            // another instance seeded at the same moment
        }
    }

    private void add(String name, String description, long budget) {
        Category c = new Category();
        c.setName(name);
        c.setDescription(description);
        c.setMonthlyBudget(BigDecimal.valueOf(budget));
        c.setActive(true);
        repo.save(c);
    }
}
