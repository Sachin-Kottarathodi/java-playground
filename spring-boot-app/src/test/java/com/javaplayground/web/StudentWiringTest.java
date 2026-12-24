package com.javaplayground.web;

import com.javaplayground.web.bao.StudentBao;
import com.javaplayground.web.dao.StudentDao;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

class StudentWiringTest {
    @Test
    void injectsAllLayers() {
        try (var context = new AnnotationConfigApplicationContext(WebApplication.class)) {
            assertThat(context.getBean(StudentController.class)).isNotNull();
            assertThat(context.getBean(StudentBao.class)).isNotNull();
            assertThat(context.getBean(StudentDao.class)).isNotNull();
        }
    }
}
