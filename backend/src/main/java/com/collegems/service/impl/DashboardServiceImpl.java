package com.collegems.service.impl;

import com.collegems.dto.response.CollegeResponse;
import com.collegems.dto.response.DashboardSummaryResponse;
import com.collegems.dto.response.RecentActivityResponse;
import com.collegems.entity.College;
import com.collegems.mapper.CollegeMapper;
import com.collegems.repository.AttendanceRepository;
import com.collegems.repository.CollegeRepository;
import com.collegems.repository.CourseRepository;
import com.collegems.repository.DepartmentRepository;
import com.collegems.repository.FacultyRepository;
import com.collegems.repository.ResultRepository;
import com.collegems.repository.StudentRepository;
import com.collegems.service.DashboardService;
import com.collegems.util.StatisticsUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final CollegeRepository collegeRepository;
    private final DepartmentRepository departmentRepository;
    private final StudentRepository studentRepository;
    private final FacultyRepository facultyRepository;
    private final CourseRepository courseRepository;
    private final AttendanceRepository attendanceRepository;
    private final ResultRepository resultRepository;
    private final CollegeMapper collegeMapper;

    @Override
    @Transactional(readOnly = true)
    public DashboardSummaryResponse getGlobalDashboard() {
        long totalColleges = collegeRepository.count();
        long totalDepartments = departmentRepository.count();
        long totalStudents = studentRepository.count();
        long totalFaculty = facultyRepository.count();
        long totalCourses = courseRepository.count();

        long presentCount = attendanceRepository.countByStatus("PRESENT");
        long totalAttendance = attendanceRepository.count();
        double overallAttendancePercentage = StatisticsUtils.percentage(presentCount, totalAttendance);

        long passCount = resultRepository.countByStatus("PASS");
        long totalResults = resultRepository.count();
        double overallPassPercentage = StatisticsUtils.percentage(passCount, totalResults);

        List<College> colleges = collegeRepository.findAll();
        List<CollegeResponse> collegeResponses = colleges.stream()
                .map(college -> {
                    CollegeResponse resp = collegeMapper.toResponse(college);
                    resp.setDepartmentCount((int) departmentRepository.countByCollegeId(college.getId()));
                    resp.setStudentCount((int) studentRepository.countByCollegeId(college.getId()));
                    resp.setFacultyCount((int) facultyRepository.countByCollegeId(college.getId()));
                    resp.setCourseCount((int) courseRepository.countByCollegeId(college.getId()));
                    return resp;
                })
                .collect(Collectors.toList());

        Map<String, Long> studentsPerCollege = StatisticsUtils.toCountMap(studentRepository.countByCollegeAll());
        Map<String, Long> facultyPerCollege = StatisticsUtils.toCountMap(facultyRepository.countByCollegeAll());
        Map<String, Long> departmentsPerCollege = collegeResponses.stream()
                .collect(Collectors.toMap(CollegeResponse::getName,
                        c -> c.getDepartmentCount().longValue(),
                        (a, b) -> a,
                        java.util.LinkedHashMap::new));

        Map<String, Long> studentsPerDepartmentType = studentRepository.findAll().stream()
                .filter(s -> s.getDepartment() != null)
                .collect(Collectors.groupingBy(
                        s -> s.getDepartment().getName(),
                        java.util.LinkedHashMap::new,
                        Collectors.counting()));

        List<RecentActivityResponse> recentActivities = buildGlobalRecentActivities();

        return DashboardSummaryResponse.builder()
                .totalColleges(totalColleges)
                .totalDepartments(totalDepartments)
                .totalStudents(totalStudents)
                .totalFaculty(totalFaculty)
                .totalCourses(totalCourses)
                .overallAttendancePercentage(overallAttendancePercentage)
                .overallPassPercentage(overallPassPercentage)
                .colleges(collegeResponses)
                .studentsPerCollege(studentsPerCollege)
                .facultyPerCollege(facultyPerCollege)
                .departmentsPerCollege(departmentsPerCollege)
                .studentsPerDepartmentType(studentsPerDepartmentType)
                .recentActivities(recentActivities)
                .build();
    }

    private List<RecentActivityResponse> buildGlobalRecentActivities() {
        return studentRepository.findAll().stream()
                .sorted(Comparator.comparing(com.collegems.entity.Student::getCreatedAt,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(10)
                .map(s -> RecentActivityResponse.builder()
                        .activityType("STUDENT_ADDED")
                        .description("New student admitted")
                        .entityName(s.getFirstName() + " " + s.getLastName())
                        .collegeId(s.getCollege() != null ? s.getCollege().getId() : null)
                        .collegeName(s.getCollege() != null ? s.getCollege().getName() : null)
                        .timestamp(s.getCreatedAt() != null ? s.getCreatedAt() : LocalDateTime.now())
                        .build())
                .collect(Collectors.toList());
    }
}
