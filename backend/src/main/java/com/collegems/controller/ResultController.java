package com.collegems.controller;

import com.collegems.dto.request.ResultRequest;
import com.collegems.dto.response.ApiResponse;
import com.collegems.dto.response.PagedResponse;
import com.collegems.dto.response.ResultResponse;
import com.collegems.service.ResultService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/results")
@RequiredArgsConstructor
@Tag(name = "Result Management", description = "CRUD APIs for managing student academic results")
public class ResultController {

    private final ResultService resultService;

    @Operation(summary = "Create a new result record",
            description = "Grade, grade point, and pass/fail status are auto-computed from marks if not provided")
    @PostMapping
    public ResponseEntity<ApiResponse<ResultResponse>> createResult(@Valid @RequestBody ResultRequest request) {
        ResultResponse response = resultService.createResult(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Result created successfully"));
    }

    @Operation(summary = "Get a result by ID")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ResultResponse>> getResultById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(resultService.getResultById(id)));
    }

    @Operation(summary = "Get paginated results for a college with optional student/course/semester/status filters")
    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<ResultResponse>>> getResults(
            @RequestParam Long collegeId,
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) String semester,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        PagedResponse<ResultResponse> response = resultService.getResultsByCollege(
                collegeId, studentId, courseId, semester, status, page, size, sortBy, sortDir);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Update an existing result")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ResultResponse>> updateResult(@PathVariable Long id,
                                                                       @Valid @RequestBody ResultRequest request) {
        ResultResponse response = resultService.updateResult(id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Result updated successfully"));
    }

    @Operation(summary = "Delete a result")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteResult(@PathVariable Long id) {
        resultService.deleteResult(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Result deleted successfully"));
    }
}
