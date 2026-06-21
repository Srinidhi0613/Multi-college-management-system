package com.collegems.service.impl;

import com.collegems.dto.request.CollegeRequest;
import com.collegems.dto.response.CollegeDashboardResponse;
import com.collegems.dto.response.CollegeResponse;
import com.collegems.dto.response.DepartmentResponse;
import com.collegems.dto.response.PagedResponse;
import com.collegems.dto.response.RecentActivityResponse;
import com.collegems.entity.College;
import com.collegems.exception.BusinessRuleException;
import com.collegems.exception.DuplicateResourceException;
import com.collegems.exception.ResourceNotFoundException;
import com.collegems.mapper.CollegeMapper;
import com.collegems.mapper.DepartmentMapper;
import com.collegems.repository.AttendanceRepository;
import com.collegems.repository.CollegeRepository;
import com.collegems.repository.CourseRepository;
import com.collegems.repository.DepartmentRepository;
import com.collegems.repository.FacultyRepository;
import com.collegems.repository.ResultRepository;
import com.collegems.repository.StudentRepository;
import com.collegems.service.CollegeService;
import com.collegems.util.PageUtils;
import com.collegems.util.StatisticsUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
public class CollegeServiceImpl implements CollegeService {

    private final CollegeRepository collegeRepository;
    private final DepartmentRepository departmentRepository;
    private final StudentRepository studentRepository;
    private final FacultyRepository facultyRepository;
    private final CourseRepository courseRepository;
    private final AttendanceRepository attendanceRepository;
    private final ResultRepository resultRepository;

    private final CollegeMapper collegeMapper;
    private final DepartmentMapper departmentMapper;

    @Override
    @Transactional
    public CollegeResponse createCollege(CollegeRequest request) {
        if (collegeRepository.existsByCollegeCode(request.getCollegeCode())) {
            throw new DuplicateResourceException("College", "collegeCode", request.getCollegeCode());
        }
        if (request.getEmail() != null && !request.getEmail().isBlank()
                && collegeRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("College", "email", request.getEmail());
        }

        College college = collegeMapper.toEntity(request);
        if (college.getStatus() == null || college.getStatus().isBlank()) {
            college.setStatus("ACTIVE");
        }
        College saved = collegeRepository.save(college);
        log.info("Created new college: id={}, code={}", saved.getId(), saved.getCollegeCode());
        return enrichWithCounts(collegeMapper.toResponse(saved));
    }

    @Override
    @Transactional(readOnly = true)
    public CollegeResponse getCollegeById(Long id) {
        College college = findCollegeOrThrow(id);
        return enrichWithCounts(collegeMapper.toResponse(college));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<CollegeResponse> getAllColleges(String search, String status, int page, int size, String sortBy, String sortDir) {
        Pageable pageable = PageUtils.buildPageable(page, size, sortBy, sortDir);
        Page<College> collegePage = collegeRepository.searchColleges(PageUtils.buildLikePattern(search), blankToNull(status), pageable);
        Page<CollegeResponse> responsePage = collegePage.map(collegeMapper::toResponse)
                .map(this::enrichWithCounts);
        return PagedResponse.from(responsePage);
    }

    @Override
    @Transactional
    public CollegeResponse updateCollege(Long id, CollegeRequest request) {
        College college = findCollegeOrThrow(id);

        if (!college.getCollegeCode().equals(request.getCollegeCode())
                && collegeRepository.existsByCollegeCode(request.getCollegeCode())) {
            throw new DuplicateResourceException("College", "collegeCode", request.getCollegeCode());
        }

        collegeMapper.updateEntityFromRequest(request, college);
        College updated = collegeRepository.save(college);
        log.info("Updated college: id={}", updated.getId());
        return enrichWithCounts(collegeMapper.toResponse(updated));
    }

    @Override
    @Transactional
    public void deleteCollege(Long id) {
        College college = findCollegeOrThrow(id);
        long studentCount = studentRepository.countByCollegeId(id);
        if (studentCount > 0) {
            throw new BusinessRuleException(
                    "Cannot delete college '" + college.getName() + "' because it has " + studentCount +
                            " associated student(s). Please remove or reassign students first.");
        }
        collegeRepository.delete(college);
        log.info("Deleted college: id={}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public CollegeDashboardResponse getCollegeDashboard(Long id) {
        College college = findCollegeOrThrow(id);

        long totalDepartments = departmentRepository.countByCollegeId(id);
        long totalStudents = studentRepository.countByCollegeId(id);
        long totalFaculty = facultyRepository.countByCollegeId(id);
        long totalCourses = courseRepository.countByCollegeId(id);

        long presentCount = attendanceRepository.countByCollegeIdAndStatus(id, "PRESENT");
        long totalAttendanceRecords = attendanceRepository.countByCollegeId(id);
        double attendancePercentage = StatisticsUtils.percentage(presentCount, totalAttendanceRecords);

        long passCount = resultRepository.countByCollegeIdAndStatus(id, "PASS");
        long totalResults = resultRepository.countByCollegeId(id);
        double passPercentage = StatisticsUtils.percentage(passCount, totalResults);

        Double avgGradePoint = resultRepository.averageGradePointForCollege(id);

        List<DepartmentResponse> departments = departmentRepository.findByCollegeId(id).stream()
                .map(dept -> {
                    DepartmentResponse resp = departmentMapper.toResponse(dept);
                    resp.setStudentCount((int) studentRepository.countByDepartmentId(dept.getId()));
                    resp.setFacultyCount((int) facultyRepository.countByDepartmentId(dept.getId()));
                    resp.setCourseCount((int) courseRepository.countByDepartmentId(dept.getId()));
                    return resp;
                })
                .collect(Collectors.toList());

        Map<String, Long> studentsByDepartment = StatisticsUtils.toCountMap(
                studentRepository.countByDepartmentForCollege(id));
        Map<String, Long> facultyByDepartment = StatisticsUtils.toCountMap(
                facultyRepository.countByDepartmentForCollege(id));
        Map<String, Long> studentsByYear = StatisticsUtils.toCountMap(
                studentRepository.countByYearForCollege(id));
        Map<String, Long> genderDistribution = StatisticsUtils.toCountMap(
                studentRepository.countByGenderForCollege(id));
        Map<String, Long> gradeDistribution = StatisticsUtils.toCountMap(
                resultRepository.gradeDistributionForCollege(id));

        Map<String, Double> attendanceTrend = attendanceRepository.monthlyAttendanceTrend(id).stream()
                .collect(Collectors.toMap(
                        row -> (String) row[0],
                        row -> StatisticsUtils.percentage(((Number) row[1]).longValue(), ((Number) row[2]).longValue()),
                        (a, b) -> a,
                        java.util.LinkedHashMap::new
                ));

        List<RecentActivityResponse> recentActivities = buildRecentActivities(college);

        return CollegeDashboardResponse.builder()
                .college(enrichWithCounts(collegeMapper.toResponse(college)))
                .totalDepartments(totalDepartments)
                .totalStudents(totalStudents)
                .totalFaculty(totalFaculty)
                .totalCourses(totalCourses)
                .attendancePercentage(attendancePercentage)
                .passPercentage(passPercentage)
                .averageGradePoint(avgGradePoint != null ? StatisticsUtils.round(avgGradePoint) : 0.0)
                .departments(departments)
                .studentsByDepartment(studentsByDepartment)
                .facultyByDepartment(facultyByDepartment)
                .studentsByYear(studentsByYear)
                .genderDistribution(genderDistribution)
                .attendanceTrend(attendanceTrend)
                .gradeDistribution(gradeDistribution)
                .recentActivities(recentActivities)
                .build();
    }

    private List<RecentActivityResponse> buildRecentActivities(College college) {
        return studentRepository.findByCollegeId(college.getId()).stream()
                .sorted(Comparator.comparing(com.collegems.entity.Student::getCreatedAt,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(5)
                .map(s -> RecentActivityResponse.builder()
                        .activityType("STUDENT_ADDED")
                        .description("New student admitted")
                        .entityName(s.getFirstName() + " " + s.getLastName())
                        .collegeId(college.getId())
                        .collegeName(college.getName())
                        .timestamp(s.getCreatedAt() != null ? s.getCreatedAt() : LocalDateTime.now())
                        .build())
                .collect(Collectors.toList());
    }

    private CollegeResponse enrichWithCounts(CollegeResponse response) {
        response.setDepartmentCount((int) departmentRepository.countByCollegeId(response.getId()));
        response.setStudentCount((int) studentRepository.countByCollegeId(response.getId()));
        response.setFacultyCount((int) facultyRepository.countByCollegeId(response.getId()));
        response.setCourseCount((int) courseRepository.countByCollegeId(response.getId()));
        return response;
    }

    private College findCollegeOrThrow(Long id) {
        return collegeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("College", "id", id));
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value;
    }
}
