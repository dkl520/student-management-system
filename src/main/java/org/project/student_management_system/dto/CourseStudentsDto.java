package org.project.student_management_system.dto;

import java.util.List;

public record CourseStudentsDto(
        Long id,
        String courseCode,
        String name,
        String description,
        List<StudentDto> students) {
}