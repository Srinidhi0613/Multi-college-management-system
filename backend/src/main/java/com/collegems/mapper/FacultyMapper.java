package com.collegems.mapper;

import com.collegems.dto.request.FacultyRequest;
import com.collegems.dto.response.FacultyResponse;
import com.collegems.entity.Course;
import com.collegems.entity.Faculty;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface FacultyMapper {

    @Mapping(target = "college", ignore = true)
    @Mapping(target = "department", ignore = true)
    @Mapping(target = "courses", ignore = true)
    Faculty toEntity(FacultyRequest request);

    @Mapping(target = "fullName", expression = "java(faculty.getFirstName() + \" \" + faculty.getLastName())")
    @Mapping(target = "collegeId", source = "college.id")
    @Mapping(target = "collegeName", source = "college.name")
    @Mapping(target = "departmentId", source = "department.id")
    @Mapping(target = "departmentName", source = "department.name")
    @Mapping(target = "courseNames", source = "courses", qualifiedByName = "coursesToNames")
    FacultyResponse toResponse(Faculty faculty);

    @Mapping(target = "college", ignore = true)
    @Mapping(target = "department", ignore = true)
    @Mapping(target = "courses", ignore = true)
    void updateEntityFromRequest(FacultyRequest request, @MappingTarget Faculty faculty);

    @org.mapstruct.Named("coursesToNames")
    default List<String> coursesToNames(List<Course> courses) {
        if (courses == null) {
            return List.of();
        }
        return courses.stream().map(Course::getCourseName).collect(Collectors.toList());
    }
}
