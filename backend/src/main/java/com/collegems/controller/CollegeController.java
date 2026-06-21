package com.collegems.controller;

import com.collegems.dto.request.CollegeRequest;
import com.collegems.dto.response.ApiResponse;
import com.collegems.dto.response.CollegeDashboardResponse;
import com.collegems.dto.response.CollegeResponse;
import com.collegems.dto.response.PagedResponse;
import com.collegems.service.CollegeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/colleges")
@RequiredArgsConstructor
@Tag(name = "College Management", description = "APIs for managing colleges and viewing their dashboards")
public class CollegeController {

    private final CollegeService collegeService;

    @Operation(summary = "Create a new college")
    @PostMapping
    public ResponseEntity<ApiResponse<CollegeResponse>> createCollege(@Valid @RequestBody CollegeRequest request) {
        CollegeResponse response = collegeService.createCollege(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "College created successfully"));
    }

    @Operation(summary = "Get a college by ID")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CollegeResponse>> getCollegeById(@PathVariable Long id) {
        CollegeResponse response = collegeService.getCollegeById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Get all colleges with search, filter, and pagination")
    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<CollegeResponse>>> getAllColleges(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        PagedResponse<CollegeResponse> response = collegeService.getAllColleges(search, status, page, size, sortBy, sortDir);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Update an existing college")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CollegeResponse>> updateCollege(@PathVariable Long id,
                                                                        @Valid @RequestBody CollegeRequest request) {
        CollegeResponse response = collegeService.updateCollege(id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "College updated successfully"));
    }

    @Operation(summary = "Delete a college")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCollege(@PathVariable Long id) {
        collegeService.deleteCollege(id);
        return ResponseEntity.ok(ApiResponse.success(null, "College deleted successfully"));
    }

    @Operation(summary = "Get the complete dashboard/analytics for a specific college",
            description = "Returns college profile, departments, student/faculty counts, attendance and " +
                    "performance statistics, and recent activities for the College Details page.")
    @GetMapping("/{id}/dashboard")
    public ResponseEntity<ApiResponse<CollegeDashboardResponse>> getCollegeDashboard(@PathVariable Long id) {
        CollegeDashboardResponse response = collegeService.getCollegeDashboard(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
