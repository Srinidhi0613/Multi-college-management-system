package com.collegems.service.impl;

import com.collegems.dto.request.StudentRequest;
import com.collegems.dto.response.PagedResponse;
import com.collegems.dto.response.StudentResponse;
import com.collegems.entity.College;
import com.collegems.entity.Course;
import com.collegems.entity.Department;
import com.collegems.entity.Student;
import com.collegems.exception.DuplicateResourceException;
import com.collegems.exception.ResourceNotFoundException;
import com.collegems.mapper.StudentMapper;
import com.collegems.repository.CollegeRepository;
import com.collegems.repository.CourseRepository;
import com.collegems.repository.DepartmentRepository;
import com.collegems.repository.StudentRepository;
import com.collegems.service.StudentService;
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
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final CollegeRepository collegeRepository;
    private final DepartmentRepository departmentRepository;
    private final CourseRepository courseRepository;
    private final StudentMapper studentMapper;

    @Override
    @Transactional
    public StudentResponse createStudent(StudentRequest request) {
        if (studentRepository.existsByRollNumber(request.getRollNumber())) {
            throw new DuplicateResourceException("Student", "rollNumber", request.getRollNumber());
        }
        if (studentRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Student", "email", request.getEmail());
        }

        College college = collegeRepository.findById(request.getCollegeId())
                .orElseThrow(() -> new ResourceNotFoundException("College", "id", request.getCollegeId()));
        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", request.getDepartmentId()));

        Student student = studentMapper.toEntity(request);
        student.setCollege(college);
        student.setDepartment(department);
        student.setCourses(resolveCourses(request.getCourseIds()));
        if (student.getStatus() == null || student.getStatus().isBlank()) {
            student.setStatus("ACTIVE");
        }

        Student saved = studentRepository.save(student);
        log.info("Created student: id={}, rollNumber={}", saved.getId(), saved.getRollNumber());
        return studentMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponse getStudentById(Long id) {
        return studentMapper.toResponse(findStudentOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<StudentResponse> getAllStudents(String search, String status, int page, int size, String sortBy, String sortDir) {
        Pageable pageable = PageUtils.buildPageable(page, size, sortBy, sortDir);
        Page<Student> studentPage = studentRepository.searchAll(PageUtils.buildLikePattern(search), blankToNull(status), pageable);
        return PagedResponse.from(studentPage.map(studentMapper::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<StudentResponse> getStudentsByCollege(Long collegeId, Long departmentId, String status, String search, int page, int size, String sortBy, String sortDir) {
        if (!collegeRepository.existsById(collegeId)) {
            throw new ResourceNotFoundException("College", "id", collegeId);
        }
        Pageable pageable = PageUtils.buildPageable(page, size, sortBy, sortDir);
        Page<Student> studentPage = studentRepository.searchByCollege(collegeId, departmentId, blankToNull(status), PageUtils.buildLikePattern(search), pageable);
        return PagedResponse.from(studentPage.map(studentMapper::toResponse));
    }

    @Override
    @Transactional
    public StudentResponse updateStudent(Long id, StudentRequest request) {
        Student student = findStudentOrThrow(id);

        if (!student.getRollNumber().equals(request.getRollNumber())
                && studentRepository.existsByRollNumber(request.getRollNumber())) {
            throw new DuplicateResourceException("Student", "rollNumber", request.getRollNumber());
        }
        if (!student.getEmail().equals(request.getEmail())
                && studentRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Student", "email", request.getEmail());
        }

        if (!student.getCollege().getId().equals(request.getCollegeId())) {
            College college = collegeRepository.findById(request.getCollegeId())
                    .orElseThrow(() -> new ResourceNotFoundException("College", "id", request.getCollegeId()));
            student.setCollege(college);
        }
        if (!student.getDepartment().getId().equals(request.getDepartmentId())) {
            Department department = departmentRepository.findById(request.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Department", "id", request.getDepartmentId()));
            student.setDepartment(department);
        }

        studentMapper.updateEntityFromRequest(request, student);
        if (request.getCourseIds() != null) {
            student.setCourses(resolveCourses(request.getCourseIds()));
        }

        Student updated = studentRepository.save(student);
        log.info("Updated student: id={}", updated.getId());
        return studentMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void deleteStudent(Long id) {
        Student student = findStudentOrThrow(id);
        studentRepository.delete(student);
        log.info("Deleted student: id={}", id);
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

    private Student findStudentOrThrow(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", id));
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value;
    }
}
