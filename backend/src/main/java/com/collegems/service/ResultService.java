package com.collegems.service;

import com.collegems.dto.request.ResultRequest;
import com.collegems.dto.response.PagedResponse;
import com.collegems.dto.response.ResultResponse;

public interface ResultService {

    ResultResponse createResult(ResultRequest request);

    ResultResponse getResultById(Long id);

    PagedResponse<ResultResponse> getResultsByCollege(Long collegeId, Long studentId, Long courseId, String semester, String status, int page, int size, String sortBy, String sortDir);

    ResultResponse updateResult(Long id, ResultRequest request);

    void deleteResult(Long id);
}
