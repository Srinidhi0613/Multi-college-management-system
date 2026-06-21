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
public class FacultyRequest {

    @NotBlank(message = "Faculty code is required")
    @Size(max = 20)
    private String facultyCode;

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

    @Size(max = 100)
    private String designation;

    @Size(max = 150)
    private String qualification;

    @Size(max = 200)
    private String specialization;

    private LocalDate joiningDate;

    private Integer experienceYears;

    private String gender;

    private String status;

    private Double salary;

    @NotNull(message = "College ID is required")
    private Long collegeId;

    @NotNull(message = "Department ID is required")
    private Long departmentId;

    private List<Long> courseIds;
}
