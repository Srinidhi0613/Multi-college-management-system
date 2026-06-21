package com.collegems.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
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
public class ResultRequest {

    @NotNull(message = "Student ID is required")
    private Long studentId;

    @NotNull(message = "Course ID is required")
    private Long courseId;

    @NotBlank(message = "Semester is required")
    private String semester;

    @PositiveOrZero(message = "Marks obtained must not be negative")
    private Double marksObtained;

    @PositiveOrZero(message = "Max marks must not be negative")
    private Double maxMarks;

    private String grade;

    private Double gradePoint;

    private String status;

    private String examType;
}
