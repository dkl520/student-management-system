package org.project.student_management_system.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.project.student_management_system.dto.StudentDto;
import org.project.student_management_system.entity.Course;
import org.project.student_management_system.entity.Student;
import org.project.student_management_system.exception.CourseNotFoundException;
import org.project.student_management_system.repository.CourseRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private CourseService courseService;

    @Test
    void getStudentsByCourseIdReturnsCourseRoster() {
        Student student = new Student(3L, "San", "Zhang", "san@example.com", "CS");
        Course course = new Course();
        course.setId(5L);
        course.setStudents(List.of(student));
        when(courseRepository.findByIdWithStudents(5L)).thenReturn(Optional.of(course));

        List<StudentDto> results = courseService.getStudentsByCourseId(5L);

        assertEquals(1, results.size());
        assertEquals(3L, results.get(0).getId());
    }

    @Test
    void getStudentsByCourseIdThrowsWhenCourseDoesNotExist() {
        when(courseRepository.findByIdWithStudents(5L)).thenReturn(Optional.empty());

        assertThrows(CourseNotFoundException.class, () -> courseService.getStudentsByCourseId(5L));
    }

    @Test
    void deletingCourseRemovesItsStudentAssociations() {
        Student student = new Student(3L, "San", "Zhang", "san@example.com", "CS");
        Course course = new Course();
        course.setId(5L);
        course.setStudents(List.of(student));
        student.getCourses().add(course);
        when(courseRepository.findByIdWithStudents(5L)).thenReturn(Optional.of(course));

        courseService.deleteCourse(5L);

        assertEquals(List.of(), student.getCourses());
        verify(courseRepository).delete(course);
    }
}