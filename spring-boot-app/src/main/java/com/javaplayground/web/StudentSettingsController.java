package com.javaplayground.web;

import com.javaplayground.web.config.StudentSettings;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class StudentSettingsController {
    private final StudentSettings primary;
    private final StudentSettings secondary;

    public StudentSettingsController(
            @Qualifier("primaryStudentSettings") StudentSettings primary,
            @Qualifier("secondaryStudentSettings") StudentSettings secondary) {
        this.primary = primary;
        this.secondary = secondary;
    }

    @GetMapping("/students/settings")
    public Map<String, StudentSettings> settings() {
        return Map.of("primary", primary, "secondary", secondary);
    }
}
