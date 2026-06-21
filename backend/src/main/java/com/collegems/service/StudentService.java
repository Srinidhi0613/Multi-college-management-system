package com.collegems.service;

import com.collegems.dto.request.StudentRequest;
import com.collegems.dto.response.PagedResponse;
import com.collegems.dto.response.StudentResponse;

public interface StudentService {

    StudentResponse createStudent(StudentRequest request);

    StudentResponse getStudentById(Long id);

    PagedResponse<StudentResponse> getAllStudents(String search, String status, int page, int size, String sortBy, String sortDir);

    PagedResponse<StudentResponse> getStudentsByCollege(Long collegeId, Long departmentId, String status, String search, int page, int size, String sortBy, String sortDir);

    StudentResponse updateStudent(Long id, StudentRequest request);

    void deleteStudent(Long id);
}
