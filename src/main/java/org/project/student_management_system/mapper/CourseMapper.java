package org.project.student_management_system.mapper;

import org.project.student_management_system.dto.CourseDto;
import org.project.student_management_system.entity.Course;

public class CourseMapper {

    public static CourseDto mapToCourseDto(Course course) {
        if (course == null) {
            return null;
        }
        return new CourseDto(
                course.getId(),
                course.getCourseCode(),
                course.getName(),
                course.getDescription()
        );
    }

    public static Course mapToCourse(CourseDto courseDto) {
        if (courseDto == null) {
            return null;
        }
        Course course = new Course();
        course.setId(courseDto.getId());
        course.setCourseCode(courseDto.getCourseCode());
        course.setName(courseDto.getName());
        course.setDescription(courseDto.getDescription());
        return course;
    }
}