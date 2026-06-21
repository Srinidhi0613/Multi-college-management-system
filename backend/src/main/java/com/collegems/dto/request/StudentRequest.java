package com.collegems.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentRequest {

    @NotBlank(message = "Roll number is required")
    @Size(max = 30)
    private String rollNumber;

    @NotBlank(message = "First name is required")
    @Size(max = 80)
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 80)
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 120)
    private String email;

    @Pattern(regexp = "^$|^[0-9+\\-() ]{7,20}$", message = "Phone number is invalid")
    private String phone;

    private LocalDate dateOfBirth;

    private String gender;

    @Size(max = 255)
    private String address;

    private LocalDate admissionDate;

    private Integer currentSemester;

    private Integer currentYear;

    private String status;

    @Size(max = 120)
    private String guardianName;

    @Pattern(regexp = "^$|^[0-9+\\-() ]{7,20}$", message = "Guardian phone number is invalid")
    private String guardianPhone;

    @NotNull(message = "College ID is required")
    private Long collegeId;

    @NotNull(message = "Department ID is required")
    private Long departmentId;

    private List<Long> courseIds;
}
