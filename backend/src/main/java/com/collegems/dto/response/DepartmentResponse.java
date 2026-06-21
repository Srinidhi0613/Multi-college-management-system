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
public class DepartmentResponse {
    private Long id;
    private String departmentCode;
    private String name;
    private String hodName;
    private String description;
    private Integer establishedYear;
    private Long collegeId;
    private String collegeName;
    private Integer studentCount;
    private Integer facultyCount;
    private Integer courseCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
