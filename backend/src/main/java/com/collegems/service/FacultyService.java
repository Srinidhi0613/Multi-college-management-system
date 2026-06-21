package com.collegems.service;

import com.collegems.dto.request.FacultyRequest;
import com.collegems.dto.response.FacultyResponse;
import com.collegems.dto.response.PagedResponse;

public interface FacultyService {

    FacultyResponse createFaculty(FacultyRequest request);

    FacultyResponse getFacultyById(Long id);

    PagedResponse<FacultyResponse> getAllFaculty(String search, String status, int page, int size, String sortBy, String sortDir);

    PagedResponse<FacultyResponse> getFacultyByCollege(Long collegeId, Long departmentId, String status, String search, int page, int size, String sortBy, String sortDir);

    FacultyResponse updateFaculty(Long id, FacultyRequest request);

    void deleteFaculty(Long id);
}
