package com.collegems.service.impl;

import com.collegems.dto.request.CourseRequest;
import com.collegems.dto.response.CourseResponse;
import com.collegems.dto.response.PagedResponse;
import com.collegems.entity.College;
import com.collegems.entity.Course;
import com.collegems.entity.Department;
import com.collegems.exception.DuplicateResourceException;
import com.collegems.exception.ResourceNotFoundException;
import com.collegems.mapper.CourseMapper;
import com.collegems.repository.CollegeRepository;
import com.collegems.repository.CourseRepository;
import com.collegems.repository.DepartmentRepository;
import com.collegems.service.CourseService;
import com.collegems.util.PageUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final CollegeRepository collegeRepository;
    private final DepartmentRepository departmentRepository;
    private final CourseMapper courseMapper;

    @Override
    @Transactional
    public CourseResponse createCourse(CourseRequest request) {
        College college = collegeRepository.findById(request.getCollegeId())
                .orElseThrow(() -> new ResourceNotFoundException("College", "id", request.getCollegeId()));
        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", request.getDepartmentId()));

        if (courseRepository.existsByCourseCodeAndCollegeId(request.getCourseCode(), request.getCollegeId())) {
            throw new DuplicateResourceException("Course", "courseCode", request.getCourseCode());
        }

        Course course = courseMapper.toEntity(request);
        course.setCollege(college);
        course.setDepartment(department);
        if (course.getStatus() == null || course.getStatus().isBlank()) {
            course.setStatus("ACTIVE");
        }

        Course saved = courseRepository.save(course);
        log.info("Created course: id={}, code={}", saved.getId(), saved.getCourseCode());
        return enrichWithCounts(courseMapper.toResponse(saved));
    }

    @Override
    @Transactional(readOnly = true)
    public CourseResponse getCourseById(Long id) {
        return enrichWithCounts(courseMapper.toResponse(findCourseOrThrow(id)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponse> getCoursesByCollege(Long collegeId) {
        ensureCollegeExists(collegeId);
        return courseRepository.findByCollegeId(collegeId).stream()
                .map(courseMapper::toResponse)
                .map(this::enrichWithCounts)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<CourseResponse> getCoursesByCollegePaged(Long collegeId, Long departmentId, String search, int page, int size, String sortBy, String sortDir) {
        ensureCollegeExists(collegeId);
        Pageable pageable = PageUtils.buildPageable(page, size, sortBy, sortDir);
        Page<Course> coursePage = courseRepository.searchByCollege(collegeId, departmentId, PageUtils.buildLikePattern(search), pageable);
        Page<CourseResponse> responsePage = coursePage.map(courseMapper::toResponse).map(this::enrichWithCounts);
        return PagedResponse.from(responsePage);
    }

    @Override
    @Transactional
    public CourseResponse updateCourse(Long id, CourseRequest request) {
        Course course = findCourseOrThrow(id);

        if (!course.getCourseCode().equals(request.getCourseCode())
                && courseRepository.existsByCourseCodeAndCollegeId(request.getCourseCode(), request.getCollegeId())) {
            throw new DuplicateResourceException("Course", "courseCode", request.getCourseCode());
        }

        if (!course.getCollege().getId().equals(request.getCollegeId())) {
            College college = collegeRepository.findById(request.getCollegeId())
                    .orElseThrow(() -> new ResourceNotFoundException("College", "id", request.getCollegeId()));
            course.setCollege(college);
        }
        if (!course.getDepartment().getId().equals(request.getDepartmentId())) {
            Department department = departmentRepository.findById(request.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Department", "id", request.getDepartmentId()));
            course.setDepartment(department);
        }

        courseMapper.updateEntityFromRequest(request, course);
        Course updated = courseRepository.save(course);
        log.info("Updated course: id={}", updated.getId());
        return enrichWithCounts(courseMapper.toResponse(updated));
    }

    @Override
    @Transactional
    public void deleteCourse(Long id) {
        Course course = findCourseOrThrow(id);
        courseRepository.delete(course);
        log.info("Deleted course: id={}", id);
    }

    private CourseResponse enrichWithCounts(CourseResponse response) {
        Course course = courseRepository.findById(response.getId()).orElse(null);
        if (course != null) {
            response.setEnrolledStudentCount(course.getStudents() != null ? course.getStudents().size() : 0);
            response.setAssignedFacultyCount(course.getFaculties() != null ? course.getFaculties().size() : 0);
        } else {
            response.setEnrolledStudentCount(0);
            response.setAssignedFacultyCount(0);
        }
        return response;
    }

    private Course findCourseOrThrow(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course", "id", id));
    }

    private void ensureCollegeExists(Long collegeId) {
        if (!collegeRepository.existsById(collegeId)) {
            throw new ResourceNotFoundException("College", "id", collegeId);
        }
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value;
    }
}
