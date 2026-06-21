package com.collegems.mapper;

import com.collegems.dto.request.CourseRequest;
import com.collegems.dto.response.CourseResponse;
import com.collegems.entity.Course;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface CourseMapper {

    @Mapping(target = "college", ignore = true)
    @Mapping(target = "department", ignore = true)
    Course toEntity(CourseRequest request);

    @Mapping(target = "collegeId", source = "college.id")
    @Mapping(target = "collegeName", source = "college.name")
    @Mapping(target = "departmentId", source = "department.id")
    @Mapping(target = "departmentName", source = "department.name")
    @Mapping(target = "enrolledStudentCount", ignore = true)
    @Mapping(target = "assignedFacultyCount", ignore = true)
    CourseResponse toResponse(Course course);

    @Mapping(target = "college", ignore = true)
    @Mapping(target = "department", ignore = true)
    void updateEntityFromRequest(CourseRequest request, @MappingTarget Course course);
}
