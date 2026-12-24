package com.javaplayground.web.dao;

import com.javaplayground.web.model.Student;

import java.util.List;
import java.util.Optional;

public interface StudentDao {
    Student save(String name);

    Optional<Student> findById(long id);

    List<Student> findAll();
}
