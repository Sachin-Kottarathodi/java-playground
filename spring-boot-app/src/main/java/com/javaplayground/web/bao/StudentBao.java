package com.javaplayground.web.bao;

import com.javaplayground.web.dao.StudentDao;
import com.javaplayground.web.model.Student;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class StudentBao {
    private final StudentDao studentDao;

    public StudentBao(StudentDao studentDao) {
        this.studentDao = studentDao;
    }

    public Student addStudent(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Student name must not be blank");
        }
        return studentDao.save(name.strip());
    }

    public Optional<Student> findStudent(long id) {
        return studentDao.findById(id);
    }

    public List<Student> findStudents(String name) {
        if (name == null || name.isBlank()) {
            return studentDao.findAll();
        }
        String filter = name.strip().toLowerCase(Locale.ROOT);
        return studentDao.findAll().stream()
                .filter(student -> student.name().toLowerCase(Locale.ROOT).contains(filter))
                .toList();
    }
}
