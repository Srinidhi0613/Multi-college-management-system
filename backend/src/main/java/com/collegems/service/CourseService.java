package com.collegems.service;

import com.collegems.dto.request.CourseRequest;
import com.collegems.dto.response.CourseResponse;
import com.collegems.dto.response.PagedResponse;

import java.util.List;

public interface CourseService {

    CourseResponse createCourse(CourseRequest request);

    CourseResponse getCourseById(Long id);

    List<CourseResponse> getCoursesByCollege(Long collegeId);

    PagedResponse<CourseResponse> getCoursesByCollegePaged(Long collegeId, Long departmentId, String search, int page, int size, String sortBy, String sortDir);

    CourseResponse updateCourse(Long id, CourseRequest request);

    void deleteCourse(Long id);
}
