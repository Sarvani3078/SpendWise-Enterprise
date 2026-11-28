package com.spendwise.report;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/** Inter-service call: Report -> Category. */
@FeignClient(name = "category-service")
public interface CategoryClient {

    @GetMapping("/api/categories")
    List<CategoryDto> categories();
}
