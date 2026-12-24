package com.javaplayground.web;

import com.javaplayground.web.config.StudentSettings;
import org.junit.jupiter.api.Test;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;

import static org.assertj.core.api.Assertions.assertThat;

class StudentSettingsTest {
    @Test
    void bindsDevelopmentSettings() {
        verifySettings("dev", 5, 3);
    }

    @Test
    void bindsProductionSettings() {
        verifySettings("prod", 50, 25);
    }

    private void verifySettings(String profile, int primaryPageSize, int secondaryPageSize) {
        try (var context = new SpringApplicationBuilder(WebApplication.class)
                .web(WebApplicationType.NONE)
                .profiles(profile)
                .run("--spring.main.banner-mode=off")) {
            var primary = context.getBean("primaryStudentSettings", StudentSettings.class);
            var secondary = context.getBean("secondaryStudentSettings", StudentSettings.class);

            assertThat(primary.getPageSize()).isEqualTo(primaryPageSize);
            assertThat(secondary.getPageSize()).isEqualTo(secondaryPageSize);
            assertThat(primary).isNotSameAs(secondary);
        }
    }
}
