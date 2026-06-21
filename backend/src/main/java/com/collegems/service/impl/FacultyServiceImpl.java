package com.collegems.service.impl;

import com.collegems.dto.request.FacultyRequest;
import com.collegems.dto.response.FacultyResponse;
import com.collegems.dto.response.PagedResponse;
import com.collegems.entity.College;
import com.collegems.entity.Course;
import com.collegems.entity.Department;
import com.collegems.entity.Faculty;
import com.collegems.exception.DuplicateResourceException;
import com.collegems.exception.ResourceNotFoundException;
import com.collegems.mapper.FacultyMapper;
import com.collegems.repository.CollegeRepository;
import com.collegems.repository.CourseRepository;
import com.collegems.repository.DepartmentRepository;
import com.collegems.repository.FacultyRepository;
import com.collegems.service.FacultyService;
import com.collegems.util.PageUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FacultyServiceImpl implements FacultyService {

    private final FacultyRepository facultyRepository;
    private final CollegeRepository collegeRepository;
    private final DepartmentRepository departmentRepository;
    private final CourseRepository courseRepository;
    private final FacultyMapper facultyMapper;

    @Override
    @Transactional
    public FacultyResponse createFaculty(FacultyRequest request) {
        if (facultyRepository.existsByFacultyCode(request.getFacultyCode())) {
            throw new DuplicateResourceException("Faculty", "facultyCode", request.getFacultyCode());
        }
        if (facultyRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Faculty", "email", request.getEmail());
        }

        College college = collegeRepository.findById(request.getCollegeId())
                .orElseThrow(() -> new ResourceNotFoundException("College", "id", request.getCollegeId()));
        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", request.getDepartmentId()));

        Faculty faculty = facultyMapper.toEntity(request);
        faculty.setCollege(college);
        faculty.setDepartment(department);
        faculty.setCourses(resolveCourses(request.getCourseIds()));
        if (faculty.getStatus() == null || faculty.getStatus().isBlank()) {
            faculty.setStatus("ACTIVE");
        }

        Faculty saved = facultyRepository.save(faculty);
        log.info("Created faculty: id={}, code={}", saved.getId(), saved.getFacultyCode());
        return facultyMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public FacultyResponse getFacultyById(Long id) {
        return facultyMapper.toResponse(findFacultyOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<FacultyResponse> getAllFaculty(String search, String status, int page, int size, String sortBy, String sortDir) {
        Pageable pageable = PageUtils.buildPageable(page, size, sortBy, sortDir);
        Page<Faculty> facultyPage = facultyRepository.searchAll(PageUtils.buildLikePattern(search), blankToNull(status), pageable);
        return PagedResponse.from(facultyPage.map(facultyMapper::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<FacultyResponse> getFacultyByCollege(Long collegeId, Long departmentId, String status, String search, int page, int size, String sortBy, String sortDir) {
        if (!collegeRepository.existsById(collegeId)) {
            throw new ResourceNotFoundException("College", "id", collegeId);
        }
        Pageable pageable = PageUtils.buildPageable(page, size, sortBy, sortDir);
        Page<Faculty> facultyPage = facultyRepository.searchByCollege(collegeId, departmentId, blankToNull(status), PageUtils.buildLikePattern(search), pageable);
        return PagedResponse.from(facultyPage.map(facultyMapper::toResponse));
    }

    @Override
    @Transactional
    public FacultyResponse updateFaculty(Long id, FacultyRequest request) {
        Faculty faculty = findFacultyOrThrow(id);

        if (!faculty.getFacultyCode().equals(request.getFacultyCode())
                && facultyRepository.existsByFacultyCode(request.getFacultyCode())) {
            throw new DuplicateResourceException("Faculty", "facultyCode", request.getFacultyCode());
        }
        if (!faculty.getEmail().equals(request.getEmail())
                && facultyRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Faculty", "email", request.getEmail());
        }

        if (!faculty.getCollege().getId().equals(request.getCollegeId())) {
            College college = collegeRepository.findById(request.getCollegeId())
                    .orElseThrow(() -> new ResourceNotFoundException("College", "id", request.getCollegeId()));
            faculty.setCollege(college);
        }
        if (!faculty.getDepartment().getId().equals(request.getDepartmentId())) {
            Department department = departmentRepository.findById(request.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Department", "id", request.getDepartmentId()));
            faculty.setDepartment(department);
        }

        facultyMapper.updateEntityFromRequest(request, faculty);
        if (request.getCourseIds() != null) {
            faculty.setCourses(resolveCourses(request.getCourseIds()));
        }

        Faculty updated = facultyRepository.save(faculty);
        log.info("Updated faculty: id={}", updated.getId());
        return facultyMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void deleteFaculty(Long id) {
        Faculty faculty = findFacultyOrThrow(id);
        facultyRepository.delete(faculty);
        log.info("Deleted faculty: id={}", id);
    }

    private List<Course> resolveCourses(List<Long> courseIds) {
        if (courseIds == null || courseIds.isEmpty()) {
            return new java.util.ArrayList<>();
        }
        List<Course> courses = courseRepository.findAllById(courseIds);
        if (courses.size() != courseIds.size()) {
            throw new ResourceNotFoundException("One or more course IDs were not found");
        }
        return courses;
    }

    private Faculty findFacultyOrThrow(Long id) {
        return facultyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty", "id", id));
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value;
    }
}
