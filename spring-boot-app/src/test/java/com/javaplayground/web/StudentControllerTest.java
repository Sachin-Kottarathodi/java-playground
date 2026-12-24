package com.javaplayground.web;

import com.javaplayground.web.bao.StudentBao;
import com.javaplayground.web.dao.InMemoryStudentDao;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class StudentControllerTest {
    private final MockMvc mvc = MockMvcBuilders
            .standaloneSetup(new StudentController(new StudentBao(new InMemoryStudentDao())))
            .setControllerAdvice(new GlobalExceptionHandler(), new StudentExceptionHandler())
            .build();

    @Test
    void returnsGreeting() throws Exception {
        mvc.perform(get("/hello"))
                .andExpect(status().isOk())
                .andExpect(content().string("Hello from Spring Boot!"));
    }

    @Test
    void createsAndFindsStudents() throws Exception {
        mvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Asha\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/students/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Asha"));

        mvc.perform(get("/students/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Asha"));
        mvc.perform(get("/students").param("name", "ash"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Asha"));
        mvc.perform(get("/students").param("name", "unknown"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void rejectsBlankNamesAndReturnsNotFoundForMissingStudents() throws Exception {
        mvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"  \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Student name must not be blank"));
        mvc.perform(get("/students/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void bindsTrimmedNameAndAddsModelAttribute() throws Exception {
        mvc.perform(get("/students/greeting").param("name", "  Asha  "))
                .andExpect(status().isOk())
                .andExpect(content().string("Hello, Asha from Student API!"));

        mvc.perform(get("/students/greeting"))
                .andExpect(status().isOk())
                .andExpect(content().string("Hello, guest from Student API!"));
    }

    @Test
    void usesGlobalAdviceForOtherControllers() throws Exception {
        @RestController
        class OtherController {
            @GetMapping("/other")
            public String fail() {
                throw new IllegalArgumentException("Example failure");
            }
        }

        MockMvc otherMvc = MockMvcBuilders.standaloneSetup(new OtherController())
                .setControllerAdvice(new StudentExceptionHandler(), new GlobalExceptionHandler())
                .build();

        otherMvc.perform(get("/other"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Invalid request argument"));
    }

    @Test
    void keepsOriginalEndpointWorking() throws Exception {
        mvc.perform(post("/addSomething")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("Asha"))
                .andExpect(status().isOk())
                .andExpect(content().string("Student Asha added successfully!"));
        mvc.perform(get("/students/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Asha"));
    }
}
