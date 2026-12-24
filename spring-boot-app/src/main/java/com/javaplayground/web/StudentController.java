package com.javaplayground.web;

import com.javaplayground.web.bao.StudentBao;
import com.javaplayground.web.model.CreateStudentRequest;
import com.javaplayground.web.model.Student;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/student")
public class StudentController {
    private final StudentBao studentBao;

    public StudentController(StudentBao studentBao) {
        this.studentBao = studentBao;
    }

    @GetMapping("/hello")
    public String hello() {
        return "Hello from Spring Boot!";
    }

    @PostMapping("/addSomething")
    public String addStudent(@RequestBody String name) {
        Student student = studentBao.addStudent(name);
        return "Student " + student.name() + " added successfully!";
    }

    @PostMapping("/students")
    public ResponseEntity<Student> createStudent(@RequestBody CreateStudentRequest request) {
        Student student = studentBao.addStudent(request.name());
        return ResponseEntity.created(URI.create("/students/" + student.id())).body(student);
    }

    @GetMapping("/students")
    public List<Student> getStudents(@RequestParam(name = "name", required = false) String name) {
        return studentBao.findStudents(name);
    }

    @GetMapping("/students/greeting")
    public String greetStudent(@RequestParam(name = "name", defaultValue = "guest") String name,
                               @ModelAttribute("studentApiName") String apiName) {
        return "Hello, " + name + " from " + apiName + "!";
    }

    @GetMapping("/students/{id}")
    public ResponseEntity<Student> getStudent(@PathVariable("id") long id) {
        Student student = studentBao.findStudent(id).get();
//                .orElseThrow(() -> new StudentNotFoundException(id));
        return ResponseEntity.ok(student);
    }
}
