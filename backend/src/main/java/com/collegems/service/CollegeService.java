package com.collegems.service;

import com.collegems.dto.request.CollegeRequest;
import com.collegems.dto.response.CollegeDashboardResponse;
import com.collegems.dto.response.CollegeResponse;
import com.collegems.dto.response.PagedResponse;

public interface CollegeService {

    CollegeResponse createCollege(CollegeRequest request);

    CollegeResponse getCollegeById(Long id);

    PagedResponse<CollegeResponse> getAllColleges(String search, String status, int page, int size, String sortBy, String sortDir);

    CollegeResponse updateCollege(Long id, CollegeRequest request);

    void deleteCollege(Long id);

    CollegeDashboardResponse getCollegeDashboard(Long id);
}
