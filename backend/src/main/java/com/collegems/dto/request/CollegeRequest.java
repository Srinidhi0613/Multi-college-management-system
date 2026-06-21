package com.collegems.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CollegeRequest {

    @NotBlank(message = "College code is required")
    @Size(max = 20, message = "College code must not exceed 20 characters")
    private String collegeCode;

    @NotBlank(message = "College name is required")
    @Size(max = 150, message = "College name must not exceed 150 characters")
    private String name;

    @Size(max = 255)
    private String address;

    @Size(max = 100)
    private String city;

    @Size(max = 100)
    private String state;

    @Pattern(regexp = "^$|^[0-9]{4,10}$", message = "Pincode must be numeric")
    private String pincode;

    @Size(max = 100)
    private String country;

    @Email(message = "Email must be valid")
    @Size(max = 120)
    private String email;

    @Pattern(regexp = "^$|^[0-9+\\-() ]{7,20}$", message = "Phone number is invalid")
    private String phone;

    @Size(max = 255)
    private String website;

    private LocalDate establishedDate;

    @Size(max = 120)
    private String principalName;

    private String status;

    @Size(max = 50)
    private String accreditation;

    @Size(max = 500)
    private String logoUrl;
}
