package com.collegems.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseRequest {

    @NotBlank(message = "Course code is required")
    @Size(max = 20)
    private String courseCode;

    @NotBlank(message = "Course name is required")
    @Size(max = 150)
    private String courseName;

    @Positive(message = "Credit hours must be positive")
    private Integer creditHours;

    private String semester;

    private String courseType;

    @Size(max = 500)
    private String description;

    @Positive(message = "Max seats must be positive")
    private Integer maxSeats;

    private String status;

    @NotNull(message = "College ID is required")
    private Long collegeId;

    @NotNull(message = "Department ID is required")
    private Long departmentId;
}
