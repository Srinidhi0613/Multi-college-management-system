package com.collegems.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class DepartmentRequest {

    @NotBlank(message = "Department code is required")
    @Size(max = 20)
    private String departmentCode;

    @NotBlank(message = "Department name is required")
    @Size(max = 120)
    private String name;

    @Size(max = 120)
    private String hodName;

    @Size(max = 500)
    private String description;

    private Integer establishedYear;

    @NotNull(message = "College ID is required")
    private Long collegeId;
}
