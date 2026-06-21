package com.collegems.service;

import com.collegems.dto.request.AttendanceRequest;
import com.collegems.dto.response.AttendanceResponse;
import com.collegems.dto.response.PagedResponse;

public interface AttendanceService {

    AttendanceResponse markAttendance(AttendanceRequest request);

    AttendanceResponse getAttendanceById(Long id);

    PagedResponse<AttendanceResponse> getAttendanceByCollege(Long collegeId, Long studentId, Long courseId, String status, int page, int size, String sortBy, String sortDir);

    AttendanceResponse updateAttendance(Long id, AttendanceRequest request);

    void deleteAttendance(Long id);
}
