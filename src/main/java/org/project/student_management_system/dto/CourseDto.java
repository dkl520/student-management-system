package org.project.student_management_system.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tools.jackson.databind.annotation.JsonSerialize;
import tools.jackson.databind.ser.std.ToStringSerializer;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CourseDto {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @NotBlank(message = "courseCode cannot be blank")
    private String courseCode;

    @NotBlank(message = "name cannot be blank")
    private String name;

    private String description;
}