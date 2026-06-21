package com.collegems.mapper;

import com.collegems.dto.request.CollegeRequest;
import com.collegems.dto.response.CollegeResponse;
import com.collegems.entity.College;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface CollegeMapper {

    College toEntity(CollegeRequest request);

    // Note: count fields (departmentCount, studentCount, facultyCount, courseCount) are
    // intentionally NOT mapped here because the source collections are lazily loaded.
    // The service layer populates these counts explicitly via lightweight repository
    // count queries to avoid LazyInitializationException and N+1 query problems.
    @Mapping(target = "departmentCount", ignore = true)
    @Mapping(target = "studentCount", ignore = true)
    @Mapping(target = "facultyCount", ignore = true)
    @Mapping(target = "courseCount", ignore = true)
    CollegeResponse toResponse(College college);

    void updateEntityFromRequest(CollegeRequest request, @MappingTarget College college);
}
