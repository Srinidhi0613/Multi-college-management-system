package com.collegems.mapper;

import com.collegems.dto.request.AttendanceRequest;
import com.collegems.dto.response.AttendanceResponse;
import com.collegems.entity.Attendance;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface AttendanceMapper {

    @Mapping(target = "student", ignore = true)
    @Mapping(target = "course", ignore = true)
    Attendance toEntity(AttendanceRequest request);

    @Mapping(target = "studentId", source = "student.id")
    @Mapping(target = "studentName", expression = "java(attendance.getStudent().getFirstName() + \" \" + attendance.getStudent().getLastName())")
    @Mapping(target = "studentRollNumber", source = "student.rollNumber")
    @Mapping(target = "courseId", source = "course.id")
    @Mapping(target = "courseName", source = "course.courseName")
    AttendanceResponse toResponse(Attendance attendance);

    @Mapping(target = "student", ignore = true)
    @Mapping(target = "course", ignore = true)
    void updateEntityFromRequest(AttendanceRequest request, @MappingTarget Attendance attendance);
}
