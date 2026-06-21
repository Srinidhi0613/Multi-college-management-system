package com.collegems.controller;

import com.collegems.dto.request.AttendanceRequest;
import com.collegems.dto.response.ApiResponse;
import com.collegems.dto.response.AttendanceResponse;
import com.collegems.dto.response.PagedResponse;
import com.collegems.service.AttendanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/attendance")
@RequiredArgsConstructor
@Tag(name = "Attendance Management", description = "CRUD APIs for managing student attendance records")
public class AttendanceController {

    private final AttendanceService attendanceService;

    @Operation(summary = "Mark/create a new attendance record")
    @PostMapping
    public ResponseEntity<ApiResponse<AttendanceResponse>> markAttendance(@Valid @RequestBody AttendanceRequest request) {
        AttendanceResponse response = attendanceService.markAttendance(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Attendance marked successfully"));
    }

    @Operation(summary = "Get an attendance record by ID")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AttendanceResponse>> getAttendanceById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(attendanceService.getAttendanceById(id)));
    }

    @Operation(summary = "Get paginated attendance records for a college with optional student/course/status filters")
    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<AttendanceResponse>>> getAttendance(
            @RequestParam Long collegeId,
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "attendanceDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        PagedResponse<AttendanceResponse> response = attendanceService.getAttendanceByCollege(
                collegeId, studentId, courseId, status, page, size, sortBy, sortDir);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Update an existing attendance record")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<AttendanceResponse>> updateAttendance(@PathVariable Long id,
                                                                              @Valid @RequestBody AttendanceRequest request) {
        AttendanceResponse response = attendanceService.updateAttendance(id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Attendance updated successfully"));
    }

    @Operation(summary = "Delete an attendance record")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAttendance(@PathVariable Long id) {
        attendanceService.deleteAttendance(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Attendance record deleted successfully"));
    }
}
