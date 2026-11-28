package com.spendwise.category;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "eureka.client.enabled=false",
        "spring.cloud.discovery.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:categorytest"
})
@AutoConfigureMockMvc
class CategoryApiIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Test
    void seededCategoriesAreListed() throws Exception {
        mvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name", hasItem("Travel")));
    }

    @Test
    void hrCanCreateCategory() throws Exception {
        mvc.perform(post("/api/categories")
                        .header("X-User-Role", "HR")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Wellness\",\"description\":\"Health\",\"monthlyBudget\":25000}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Wellness"));
    }

    @Test
    void employeeCannotCreateCategory() throws Exception {
        mvc.perform(post("/api/categories")
                        .header("X-User-Role", "EMPLOYEE")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Hacks\",\"monthlyBudget\":1}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void duplicateNameIsRejected() throws Exception {
        mvc.perform(post("/api/categories")
                        .header("X-User-Role", "HR")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Travel\",\"monthlyBudget\":10}"))
                .andExpect(status().isConflict());
    }
}
