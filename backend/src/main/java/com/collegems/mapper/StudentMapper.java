package com.collegems.mapper;

import com.collegems.dto.request.StudentRequest;
import com.collegems.dto.response.StudentResponse;
import com.collegems.entity.Course;
import com.collegems.entity.Student;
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
public interface StudentMapper {

    @Mapping(target = "college", ignore = true)
    @Mapping(target = "department", ignore = true)
    @Mapping(target = "courses", ignore = true)
    Student toEntity(StudentRequest request);

    @Mapping(target = "fullName", expression = "java(student.getFirstName() + \" \" + student.getLastName())")
    @Mapping(target = "collegeId", source = "college.id")
    @Mapping(target = "collegeName", source = "college.name")
    @Mapping(target = "departmentId", source = "department.id")
    @Mapping(target = "departmentName", source = "department.name")
    @Mapping(target = "courseNames", source = "courses", qualifiedByName = "coursesToNames")
    StudentResponse toResponse(Student student);

    @Mapping(target = "college", ignore = true)
    @Mapping(target = "department", ignore = true)
    @Mapping(target = "courses", ignore = true)
    void updateEntityFromRequest(StudentRequest request, @MappingTarget Student student);

    @org.mapstruct.Named("coursesToNames")
    default List<String> coursesToNames(List<Course> courses) {
        if (courses == null) {
            return List.of();
        }
        return courses.stream().map(Course::getCourseName).collect(Collectors.toList());
    }
}
