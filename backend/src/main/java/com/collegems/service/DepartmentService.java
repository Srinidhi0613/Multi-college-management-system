package com.collegems.service;

import com.collegems.dto.request.DepartmentRequest;
import com.collegems.dto.response.DepartmentResponse;
import com.collegems.dto.response.PagedResponse;

import java.util.List;

public interface DepartmentService {

    DepartmentResponse createDepartment(DepartmentRequest request);

    DepartmentResponse getDepartmentById(Long id);

    List<DepartmentResponse> getDepartmentsByCollege(Long collegeId);

    PagedResponse<DepartmentResponse> getDepartmentsByCollegePaged(Long collegeId, String search, int page, int size, String sortBy, String sortDir);

    DepartmentResponse updateDepartment(Long id, DepartmentRequest request);

    void deleteDepartment(Long id);
}
