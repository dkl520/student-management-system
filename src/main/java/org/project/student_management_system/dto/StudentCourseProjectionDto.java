package org.project.student_management_system.dto;

public record StudentCourseProjectionDto(
        Long studentId,
        String firstName,
        String lastName,
        String email,
        String major,
        Long courseId,
        String courseCode,
        String courseName) {
}