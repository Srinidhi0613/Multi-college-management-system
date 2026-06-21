package com.collegems.service.impl;

import com.collegems.dto.request.DepartmentRequest;
import com.collegems.dto.response.DepartmentResponse;
import com.collegems.dto.response.PagedResponse;
import com.collegems.entity.College;
import com.collegems.entity.Department;
import com.collegems.exception.BusinessRuleException;
import com.collegems.exception.DuplicateResourceException;
import com.collegems.exception.ResourceNotFoundException;
import com.collegems.mapper.DepartmentMapper;
import com.collegems.repository.CollegeRepository;
import com.collegems.repository.CourseRepository;
import com.collegems.repository.DepartmentRepository;
import com.collegems.repository.FacultyRepository;
import com.collegems.repository.StudentRepository;
import com.collegems.service.DepartmentService;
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
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final CollegeRepository collegeRepository;
    private final StudentRepository studentRepository;
    private final FacultyRepository facultyRepository;
    private final CourseRepository courseRepository;
    private final DepartmentMapper departmentMapper;

    @Override
    @Transactional
    public DepartmentResponse createDepartment(DepartmentRequest request) {
        College college = collegeRepository.findById(request.getCollegeId())
                .orElseThrow(() -> new ResourceNotFoundException("College", "id", request.getCollegeId()));

        if (departmentRepository.existsByDepartmentCodeAndCollegeId(request.getDepartmentCode(), request.getCollegeId())) {
            throw new DuplicateResourceException("Department", "departmentCode", request.getDepartmentCode());
        }

        Department department = departmentMapper.toEntity(request);
        department.setCollege(college);
        Department saved = departmentRepository.save(department);
        log.info("Created department: id={}, code={}, college={}", saved.getId(), saved.getDepartmentCode(), college.getId());
        return enrichWithCounts(departmentMapper.toResponse(saved));
    }

    @Override
    @Transactional(readOnly = true)
    public DepartmentResponse getDepartmentById(Long id) {
        Department department = findDepartmentOrThrow(id);
        return enrichWithCounts(departmentMapper.toResponse(department));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepartmentResponse> getDepartmentsByCollege(Long collegeId) {
        ensureCollegeExists(collegeId);
        return departmentRepository.findByCollegeId(collegeId).stream()
                .map(departmentMapper::toResponse)
                .map(this::enrichWithCounts)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<DepartmentResponse> getDepartmentsByCollegePaged(Long collegeId, String search, int page, int size, String sortBy, String sortDir) {
        ensureCollegeExists(collegeId);
        Pageable pageable = PageUtils.buildPageable(page, size, sortBy, sortDir);
        Page<Department> departmentPage = departmentRepository.searchByCollege(collegeId, PageUtils.buildLikePattern(search), pageable);
        Page<DepartmentResponse> responsePage = departmentPage.map(departmentMapper::toResponse).map(this::enrichWithCounts);
        return PagedResponse.from(responsePage);
    }

    @Override
    @Transactional
    public DepartmentResponse updateDepartment(Long id, DepartmentRequest request) {
        Department department = findDepartmentOrThrow(id);

        if (!department.getDepartmentCode().equals(request.getDepartmentCode())
                && departmentRepository.existsByDepartmentCodeAndCollegeId(request.getDepartmentCode(), request.getCollegeId())) {
            throw new DuplicateResourceException("Department", "departmentCode", request.getDepartmentCode());
        }

        if (!department.getCollege().getId().equals(request.getCollegeId())) {
            College college = collegeRepository.findById(request.getCollegeId())
                    .orElseThrow(() -> new ResourceNotFoundException("College", "id", request.getCollegeId()));
            department.setCollege(college);
        }

        departmentMapper.updateEntityFromRequest(request, department);
        Department updated = departmentRepository.save(department);
        log.info("Updated department: id={}", updated.getId());
        return enrichWithCounts(departmentMapper.toResponse(updated));
    }

    @Override
    @Transactional
    public void deleteDepartment(Long id) {
        Department department = findDepartmentOrThrow(id);
        long studentCount = studentRepository.countByDepartmentId(id);
        if (studentCount > 0) {
            throw new BusinessRuleException(
                    "Cannot delete department '" + department.getName() + "' because it has " + studentCount +
                            " associated student(s). Please remove or reassign students first.");
        }
        departmentRepository.delete(department);
        log.info("Deleted department: id={}", id);
    }

    private DepartmentResponse enrichWithCounts(DepartmentResponse response) {
        response.setStudentCount((int) studentRepository.countByDepartmentId(response.getId()));
        response.setFacultyCount((int) facultyRepository.countByDepartmentId(response.getId()));
        response.setCourseCount((int) courseRepository.countByDepartmentId(response.getId()));
        return response;
    }

    private Department findDepartmentOrThrow(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", id));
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
