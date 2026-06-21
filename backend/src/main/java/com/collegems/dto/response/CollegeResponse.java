package com.collegems.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CollegeResponse {
    private Long id;
    private String collegeCode;
    private String name;
    private String address;
    private String city;
    private String state;
    private String pincode;
    private String country;
    private String email;
    private String phone;
    private String website;
    private LocalDate establishedDate;
    private String principalName;
    private String status;
    private String accreditation;
    private String logoUrl;
    private Integer departmentCount;
    private Integer studentCount;
    private Integer facultyCount;
    private Integer courseCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
