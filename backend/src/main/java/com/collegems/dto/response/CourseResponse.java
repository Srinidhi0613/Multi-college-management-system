package com.collegems.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseResponse {
    private Long id;
    private String courseCode;
    private String courseName;
    private Integer creditHours;
    private String semester;
    private String courseType;
    private String description;
    private Integer maxSeats;
    private String status;
    private Long collegeId;
    private String collegeName;
    private Long departmentId;
    private String departmentName;
    private Integer enrolledStudentCount;
    private Integer assignedFacultyCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
