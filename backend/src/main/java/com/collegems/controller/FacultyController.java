package com.collegems.controller;

import com.collegems.dto.request.FacultyRequest;
import com.collegems.dto.response.ApiResponse;
import com.collegems.dto.response.FacultyResponse;
import com.collegems.dto.response.PagedResponse;
import com.collegems.service.FacultyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/faculty")
@RequiredArgsConstructor
@Tag(name = "Faculty Management", description = "CRUD APIs for managing faculty members")
public class FacultyController {

    private final FacultyService facultyService;

    @Operation(summary = "Create a new faculty member")
    @PostMapping
    public ResponseEntity<ApiResponse<FacultyResponse>> createFaculty(@Valid @RequestBody FacultyRequest request) {
        FacultyResponse response = facultyService.createFaculty(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Faculty member created successfully"));
    }

    @Operation(summary = "Get a faculty member by ID")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<FacultyResponse>> getFacultyById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(facultyService.getFacultyById(id)));
    }

    @Operation(summary = "Get all faculty across all colleges with search, filter, and pagination")
    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<FacultyResponse>>> getAllFaculty(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        PagedResponse<FacultyResponse> response = facultyService.getAllFaculty(search, status, page, size, sortBy, sortDir);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Update an existing faculty member")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<FacultyResponse>> updateFaculty(@PathVariable Long id,
                                                                         @Valid @RequestBody FacultyRequest request) {
        FacultyResponse response = facultyService.updateFaculty(id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Faculty member updated successfully"));
    }

    @Operation(summary = "Delete a faculty member")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteFaculty(@PathVariable Long id) {
        facultyService.deleteFaculty(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Faculty member deleted successfully"));
    }
}
