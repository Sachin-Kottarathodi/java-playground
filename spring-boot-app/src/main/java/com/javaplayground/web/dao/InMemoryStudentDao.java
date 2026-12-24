package com.javaplayground.web.dao;

import com.javaplayground.web.model.Student;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryStudentDao implements StudentDao {
    private final ConcurrentMap<Long, Student> students = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    @Override
    public Student save(String name) {
        Student student = new Student(nextId.getAndIncrement(), name);
        students.put(student.id(), student);
        return student;
    }

    @Override
    public Optional<Student> findById(long id) {
        return Optional.ofNullable(students.get(id));
    }

    @Override
    public List<Student> findAll() {
        return students.values().stream()
                .sorted(Comparator.comparingLong(Student::id))
                .toList();
    }
}
