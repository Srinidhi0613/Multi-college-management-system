package com.collegems.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardSummaryResponse {
    private Long totalColleges;
    private Long totalDepartments;
    private Long totalStudents;
    private Long totalFaculty;
    private Long totalCourses;
    private Double overallAttendancePercentage;
    private Double overallPassPercentage;

    private List<CollegeResponse> colleges;
    private Map<String, Long> studentsPerCollege;
    private Map<String, Long> facultyPerCollege;
    private Map<String, Long> departmentsPerCollege;
    private Map<String, Long> studentsPerDepartmentType;
    private List<RecentActivityResponse> recentActivities;
}
