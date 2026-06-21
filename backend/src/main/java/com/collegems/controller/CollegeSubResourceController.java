package com.collegems.controller;

import com.collegems.dto.response.ApiResponse;
import com.collegems.dto.response.CourseResponse;
import com.collegems.dto.response.DepartmentResponse;
import com.collegems.dto.response.FacultyResponse;
import com.collegems.dto.response.PagedResponse;
import com.collegems.dto.response.StudentResponse;
import com.collegems.service.CourseService;
import com.collegems.service.DepartmentService;
import com.collegems.service.FacultyService;
import com.collegems.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Nested read endpoints scoped to a specific college:
 * GET /colleges/{id}/students, /faculty, /departments, /courses
 */
@RestController
@RequestMapping("/colleges/{collegeId}")
@RequiredArgsConstructor
@Tag(name = "College Sub-Resources", description = "Nested endpoints to fetch students, faculty, departments, and courses for a specific college")
public class CollegeSubResourceController {

    private final StudentService studentService;
    private final FacultyService facultyService;
    private final DepartmentService departmentService;
    private final CourseService courseService;

    @Operation(summary = "Get all students for a college", description = "Supports filtering by department/status, search, and pagination")
    @GetMapping("/students")
    public ResponseEntity<ApiResponse<PagedResponse<StudentResponse>>> getCollegeStudents(
            @PathVariable Long collegeId,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        PagedResponse<StudentResponse> response = studentService.getStudentsByCollege(
                collegeId, departmentId, status, search, page, size, sortBy, sortDir);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Get all faculty for a college", description = "Supports filtering by department/status, search, and pagination")
    @GetMapping("/faculty")
    public ResponseEntity<ApiResponse<PagedResponse<FacultyResponse>>> getCollegeFaculty(
            @PathVariable Long collegeId,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        PagedResponse<FacultyResponse> response = facultyService.getFacultyByCollege(
                collegeId, departmentId, status, search, page, size, sortBy, sortDir);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Get all departments for a college")
    @GetMapping("/departments")
    public ResponseEntity<ApiResponse<java.util.List<DepartmentResponse>>> getCollegeDepartments(@PathVariable Long collegeId) {
        java.util.List<DepartmentResponse> response = departmentService.getDepartmentsByCollege(collegeId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Get all courses for a college")
    @GetMapping("/courses")
    public ResponseEntity<ApiResponse<java.util.List<CourseResponse>>> getCollegeCourses(@PathVariable Long collegeId) {
        java.util.List<CourseResponse> response = courseService.getCoursesByCollege(collegeId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
