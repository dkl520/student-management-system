package org.project.student_management_system.controller;

import jakarta.validation.Valid;
import org.project.student_management_system.dto.CourseDto;
import org.project.student_management_system.dto.StudentCourseProjectionDto;
import org.project.student_management_system.dto.StudentCoursesDto;
import org.project.student_management_system.dto.StudentDto;
import org.project.student_management_system.service.StudentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/students")
public class StudentController {

    private final StudentService ss;

    public StudentController(StudentService ss) {
        this.ss = ss;
    }

    @PostMapping("/create")
    public ResponseEntity<StudentDto> createStudent(@RequestBody @Valid StudentDto studentDto) {
        StudentDto savedStudent = ss.createStudent(studentDto);
        return new ResponseEntity<>(savedStudent, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<StudentDto>> getAllStudents() {
        List<StudentDto> students = ss.getAllStudents();
        return ResponseEntity.ok(students);
    }

    @GetMapping("/query-examples/n-plus-one")
    public ResponseEntity<List<StudentCoursesDto>> getNPlusOneExample() {
        return ResponseEntity.ok(ss.getStudentsWithCoursesNPlusOneExample());
    }

    @GetMapping("/query-examples/join-fetch")
    public ResponseEntity<List<StudentCoursesDto>> getStudentsWithCoursesUsingJoinFetch() {
        return ResponseEntity.ok(ss.getStudentsWithCoursesUsingJoinFetch());
    }

    @GetMapping("/query-examples/entity-graph")
    public ResponseEntity<List<StudentCoursesDto>> getStudentsWithCoursesUsingEntityGraph() {
        return ResponseEntity.ok(ss.getStudentsWithCoursesUsingEntityGraph());
    }

    @GetMapping("/query-examples/dto-projection")
    public ResponseEntity<List<StudentCourseProjectionDto>> getStudentCourseProjections() {
        return ResponseEntity.ok(ss.getStudentCourseProjections());
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentDto> getStudentById(@PathVariable long id) {
        StudentDto studentDto = ss.getStudentById(id);
        return ResponseEntity.ok(studentDto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentDto> updateStudent(
            @PathVariable Long id,
            @RequestBody @Valid StudentDto studentDto) {
        StudentDto updatedStudent = ss.updateStudent(id, studentDto);
        return ResponseEntity.ok(updatedStudent);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable long id) {
        ss.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/courses")
    public ResponseEntity<List<CourseDto>> getCoursesByStudentId(@PathVariable Long id) {
        return ResponseEntity.ok(ss.getCoursesByStudentId(id));
    }

    @PostMapping("/{studentId}/courses/{courseId}")
    public ResponseEntity<Void> enrollStudentInCourse(
            @PathVariable Long studentId,
            @PathVariable Long courseId) {
        ss.enrollStudentInCourse(studentId, courseId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{studentId}/courses/{courseId}")
    public ResponseEntity<Void> withdrawStudentFromCourse(
            @PathVariable Long studentId,
            @PathVariable Long courseId) {
        ss.withdrawStudentFromCourse(studentId, courseId);
        return ResponseEntity.noContent().build();
    }
}
