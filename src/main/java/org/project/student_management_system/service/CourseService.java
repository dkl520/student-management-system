package org.project.student_management_system.service;

import org.project.student_management_system.dto.CourseDto;
import org.project.student_management_system.dto.CourseStudentsDto;
import org.project.student_management_system.dto.StudentDto;
import org.project.student_management_system.entity.Course;
import org.project.student_management_system.exception.CourseNotFoundException;
import org.project.student_management_system.mapper.CourseMapper;
import org.project.student_management_system.mapper.StudentMapper;
import org.project.student_management_system.repository.CourseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CourseService {

    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED)
    public CourseDto createCourse(CourseDto courseDto) {
        Course course = CourseMapper.mapToCourse(courseDto);
        return CourseMapper.mapToCourseDto(courseRepository.save(course));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED, readOnly = true)
    public List<CourseDto> getAllCourses() {
        return courseRepository.findAll().stream()
                .map(CourseMapper::mapToCourseDto)
                .toList();
    }

    @Transactional(isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED, readOnly = true)
    public CourseDto getCourseById(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new CourseNotFoundException(id));
        return CourseMapper.mapToCourseDto(course);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED, readOnly = true)
    public List<StudentDto> getStudentsByCourseId(Long id) {
        Course course = courseRepository.findByIdWithStudents(id)
                .orElseThrow(() -> new CourseNotFoundException(id));
        return course.getStudents().stream()
                .map(StudentMapper::mapToStudentDto)
                .toList();
    }

    @Transactional(isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED, readOnly = true)
    public List<CourseStudentsDto> getCoursesWithStudentsUsingBatchFetching() {
        // 访问多个课程的 LAZY 学生集合时，Hibernate 按批次查询而非逐个查询。
        return courseRepository.findAllForBatchFetching().stream()
                .map(course -> new CourseStudentsDto(
                        course.getId(),
                        course.getCourseCode(),
                        course.getName(),
                        course.getDescription(),
                        course.getStudents().stream()
                                .map(StudentMapper::mapToStudentDto)
                                .toList()))
                .toList();
    }

    @Transactional(isolation = Isolation.REPEATABLE_READ, propagation = Propagation.REQUIRED)
    public CourseDto updateCourse(Long id, CourseDto updatedCourseDto) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new CourseNotFoundException(id));
        course.setCourseCode(updatedCourseDto.getCourseCode());
        course.setName(updatedCourseDto.getName());
        course.setDescription(updatedCourseDto.getDescription());
        return CourseMapper.mapToCourseDto(courseRepository.save(course));
    }

    @Transactional(isolation = Isolation.REPEATABLE_READ, propagation = Propagation.REQUIRED)
    public void deleteCourse(Long id) {
        Course course = courseRepository.findByIdWithStudents(id)
                .orElseThrow(() -> new CourseNotFoundException(id));
        course.getStudents().forEach(student -> student.getCourses().removeIf(
                enrolledCourse -> id.equals(enrolledCourse.getId())));
        courseRepository.delete(course);
    }
}