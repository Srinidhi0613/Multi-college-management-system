package com.collegems.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FacultyResponse {
    private Long id;
    private String facultyCode;
    private String firstName;
    private String lastName;
    private String fullName;
    private String email;
    private String phone;
    private String designation;
    private String qualification;
    private String specialization;
    private LocalDate joiningDate;
    private Integer experienceYears;
    private String gender;
    private String status;
    private Double salary;
    private Long collegeId;
    private String collegeName;
    private Long departmentId;
    private String departmentName;
    private List<String> courseNames;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
