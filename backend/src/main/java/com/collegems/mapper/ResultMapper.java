package com.collegems.mapper;

import com.collegems.dto.request.ResultRequest;
import com.collegems.dto.response.ResultResponse;
import com.collegems.entity.Result;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ResultMapper {

    @Mapping(target = "student", ignore = true)
    @Mapping(target = "course", ignore = true)
    Result toEntity(ResultRequest request);

    @Mapping(target = "studentId", source = "student.id")
    @Mapping(target = "studentName", expression = "java(result.getStudent().getFirstName() + \" \" + result.getStudent().getLastName())")
    @Mapping(target = "studentRollNumber", source = "student.rollNumber")
    @Mapping(target = "courseId", source = "course.id")
    @Mapping(target = "courseName", source = "course.courseName")
    ResultResponse toResponse(Result result);

    @Mapping(target = "student", ignore = true)
    @Mapping(target = "course", ignore = true)
    void updateEntityFromRequest(ResultRequest request, @MappingTarget Result result);
}
