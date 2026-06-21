package com.collegems.service.impl;

import com.collegems.dto.request.ResultRequest;
import com.collegems.dto.response.PagedResponse;
import com.collegems.dto.response.ResultResponse;
import com.collegems.entity.Course;
import com.collegems.entity.Result;
import com.collegems.entity.Student;
import com.collegems.exception.DuplicateResourceException;
import com.collegems.exception.ResourceNotFoundException;
import com.collegems.mapper.ResultMapper;
import com.collegems.repository.CollegeRepository;
import com.collegems.repository.CourseRepository;
import com.collegems.repository.ResultRepository;
import com.collegems.repository.StudentRepository;
import com.collegems.service.ResultService;
import com.collegems.util.PageUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResultServiceImpl implements ResultService {

    private final ResultRepository resultRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final CollegeRepository collegeRepository;
    private final ResultMapper resultMapper;

    @Override
    @Transactional
    public ResultResponse createResult(ResultRequest request) {
        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", request.getStudentId()));
        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course", "id", request.getCourseId()));

        Result result = resultMapper.toEntity(request);
        result.setStudent(student);
        result.setCourse(course);
        applyGradeAndStatusDefaults(result);

        try {
            Result saved = resultRepository.save(result);
            log.info("Created result: id={}, student={}, course={}, semester={}",
                    saved.getId(), student.getId(), course.getId(), saved.getSemester());
            return resultMapper.toResponse(saved);
        } catch (org.springframework.dao.DataIntegrityViolationException ex) {
            throw new DuplicateResourceException(
                    "A result for this student, course, and semester already exists");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ResultResponse getResultById(Long id) {
        return resultMapper.toResponse(findResultOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ResultResponse> getResultsByCollege(Long collegeId, Long studentId, Long courseId, String semester, String status, int page, int size, String sortBy, String sortDir) {
        if (!collegeRepository.existsById(collegeId)) {
            throw new ResourceNotFoundException("College", "id", collegeId);
        }
        Pageable pageable = PageUtils.buildPageable(page, size, sortBy, sortDir);
        Page<Result> resultPage = resultRepository.searchByCollege(
                collegeId, studentId, courseId, blankToNull(semester), blankToNull(status), pageable);
        return PagedResponse.from(resultPage.map(resultMapper::toResponse));
    }

    @Override
    @Transactional
    public ResultResponse updateResult(Long id, ResultRequest request) {
        Result result = findResultOrThrow(id);

        if (!result.getStudent().getId().equals(request.getStudentId())) {
            Student student = studentRepository.findById(request.getStudentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Student", "id", request.getStudentId()));
            result.setStudent(student);
        }
        if (!result.getCourse().getId().equals(request.getCourseId())) {
            Course course = courseRepository.findById(request.getCourseId())
                    .orElseThrow(() -> new ResourceNotFoundException("Course", "id", request.getCourseId()));
            result.setCourse(course);
        }

        resultMapper.updateEntityFromRequest(request, result);
        applyGradeAndStatusDefaults(result);

        Result updated = resultRepository.save(result);
        log.info("Updated result: id={}", updated.getId());
        return resultMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void deleteResult(Long id) {
        Result result = findResultOrThrow(id);
        resultRepository.delete(result);
        log.info("Deleted result: id={}", id);
    }

    /**
     * Auto-computes grade, grade point, and pass/fail status from marks
     * when the caller has not explicitly supplied them.
     */
    private void applyGradeAndStatusDefaults(Result result) {
        if (result.getMaxMarks() == null) {
            result.setMaxMarks(100.0);
        }
        if (result.getMarksObtained() == null) {
            return;
        }
        double percentage = (result.getMarksObtained() / result.getMaxMarks()) * 100.0;

        if (result.getGrade() == null || result.getGrade().isBlank()) {
            result.setGrade(computeGrade(percentage));
        }
        if (result.getGradePoint() == null) {
            result.setGradePoint(computeGradePoint(percentage));
        }
        if (result.getStatus() == null || result.getStatus().isBlank()) {
            result.setStatus(percentage >= 40.0 ? "PASS" : "FAIL");
        }
    }

    private String computeGrade(double percentage) {
        if (percentage >= 90) return "A+";
        if (percentage >= 80) return "A";
        if (percentage >= 70) return "B+";
        if (percentage >= 60) return "B";
        if (percentage >= 50) return "C";
        if (percentage >= 40) return "D";
        return "F";
    }

    private double computeGradePoint(double percentage) {
        if (percentage >= 90) return 10.0;
        if (percentage >= 80) return 9.0;
        if (percentage >= 70) return 8.0;
        if (percentage >= 60) return 7.0;
        if (percentage >= 50) return 6.0;
        if (percentage >= 40) return 5.0;
        return 0.0;
    }

    private Result findResultOrThrow(Long id) {
        return resultRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Result", "id", id));
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value;
    }
}
