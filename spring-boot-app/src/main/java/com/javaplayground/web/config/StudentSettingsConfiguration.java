package com.javaplayground.web.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class StudentSettingsConfiguration {
    @Bean
    @ConfigurationProperties(prefix = "playground.students.primary")
    public StudentSettings primaryStudentSettings() {
        return new StudentSettings();
    }

    @Bean
    @ConfigurationProperties(prefix = "playground.students.secondary")
    public StudentSettings secondaryStudentSettings() {
        return new StudentSettings();
    }
}
