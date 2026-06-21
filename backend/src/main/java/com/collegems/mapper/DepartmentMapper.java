package com.collegems.mapper;

import com.collegems.dto.request.DepartmentRequest;
import com.collegems.dto.response.DepartmentResponse;
import com.collegems.entity.Department;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface DepartmentMapper {

    @Mapping(target = "college", ignore = true)
    Department toEntity(DepartmentRequest request);

    @Mapping(target = "collegeId", source = "college.id")
    @Mapping(target = "collegeName", source = "college.name")
    @Mapping(target = "studentCount", ignore = true)
    @Mapping(target = "facultyCount", ignore = true)
    @Mapping(target = "courseCount", ignore = true)
    DepartmentResponse toResponse(Department department);

    @Mapping(target = "college", ignore = true)
    void updateEntityFromRequest(DepartmentRequest request, @MappingTarget Department department);
}
