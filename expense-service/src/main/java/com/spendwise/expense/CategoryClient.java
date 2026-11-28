package com.spendwise.expense;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** Inter-service call: Expense -> Category. "category-service" is resolved through Eureka and load balanced. */
@FeignClient(name = "category-service")
public interface CategoryClient {

    @GetMapping("/api/categories/{id}")
    CategoryDto getCategory(@PathVariable("id") Long id);
}
