package org.project.student_management_system.dto;

import java.util.List;

public record StudentCoursesDto(
        Long id,
        String firstName,
        String lastName,
        String email,
        String major,
        List<CourseDto> courses) {
}