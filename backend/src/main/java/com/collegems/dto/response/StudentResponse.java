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
public class StudentResponse {
    private Long id;
    private String rollNumber;
    private String firstName;
    private String lastName;
    private String fullName;
    private String email;
    private String phone;
    private LocalDate dateOfBirth;
    private String gender;
    private String address;
    private LocalDate admissionDate;
    private Integer currentSemester;
    private Integer currentYear;
    private String status;
    private String guardianName;
    private String guardianPhone;
    private Long collegeId;
    private String collegeName;
    private Long departmentId;
    private String departmentName;
    private List<String> courseNames;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
