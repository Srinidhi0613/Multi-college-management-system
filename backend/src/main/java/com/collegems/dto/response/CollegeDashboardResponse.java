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
public class CollegeDashboardResponse {
    private CollegeResponse college;
    private Long totalDepartments;
    private Long totalStudents;
    private Long totalFaculty;
    private Long totalCourses;
    private Double attendancePercentage;
    private Double passPercentage;
    private Double averageGradePoint;

    private List<DepartmentResponse> departments;
    private Map<String, Long> studentsByDepartment;
    private Map<String, Long> facultyByDepartment;
    private Map<String, Long> studentsByYear;
    private Map<String, Long> genderDistribution;
    private Map<String, Double> attendanceTrend; // month -> %
    private Map<String, Long> gradeDistribution;
    private List<RecentActivityResponse> recentActivities;
}
