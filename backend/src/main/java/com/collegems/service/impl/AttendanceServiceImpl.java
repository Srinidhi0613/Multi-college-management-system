package com.collegems.service.impl;

import com.collegems.dto.request.AttendanceRequest;
import com.collegems.dto.response.AttendanceResponse;
import com.collegems.dto.response.PagedResponse;
import com.collegems.entity.Attendance;
import com.collegems.entity.Course;
import com.collegems.entity.Student;
import com.collegems.exception.DuplicateResourceException;
import com.collegems.exception.ResourceNotFoundException;
import com.collegems.mapper.AttendanceMapper;
import com.collegems.repository.AttendanceRepository;
import com.collegems.repository.CollegeRepository;
import com.collegems.repository.CourseRepository;
import com.collegems.repository.StudentRepository;
import com.collegems.service.AttendanceService;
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
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final CollegeRepository collegeRepository;
    private final AttendanceMapper attendanceMapper;

    @Override
    @Transactional
    public AttendanceResponse markAttendance(AttendanceRequest request) {
        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", request.getStudentId()));
        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course", "id", request.getCourseId()));

        attendanceRepository.findByStudentIdAndCourseIdAndAttendanceDate(
                        request.getStudentId(), request.getCourseId(), request.getAttendanceDate())
                .ifPresent(a -> {
                    throw new DuplicateResourceException(
                            "Attendance record already exists for this student, course and date");
                });

        Attendance attendance = attendanceMapper.toEntity(request);
        attendance.setStudent(student);
        attendance.setCourse(course);

        Attendance saved = attendanceRepository.save(attendance);
        log.info("Marked attendance: id={}, student={}, course={}, date={}",
                saved.getId(), student.getId(), course.getId(), saved.getAttendanceDate());
        return attendanceMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public AttendanceResponse getAttendanceById(Long id) {
        return attendanceMapper.toResponse(findAttendanceOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<AttendanceResponse> getAttendanceByCollege(Long collegeId, Long studentId, Long courseId, String status, int page, int size, String sortBy, String sortDir) {
        if (!collegeRepository.existsById(collegeId)) {
            throw new ResourceNotFoundException("College", "id", collegeId);
        }
        Pageable pageable = PageUtils.buildPageable(page, size, sortBy, sortDir);
        Page<Attendance> attendancePage = attendanceRepository.searchByCollege(
                collegeId, studentId, courseId, blankToNull(status), pageable);
        return PagedResponse.from(attendancePage.map(attendanceMapper::toResponse));
    }

    @Override
    @Transactional
    public AttendanceResponse updateAttendance(Long id, AttendanceRequest request) {
        Attendance attendance = findAttendanceOrThrow(id);

        if (!attendance.getStudent().getId().equals(request.getStudentId())) {
            Student student = studentRepository.findById(request.getStudentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Student", "id", request.getStudentId()));
            attendance.setStudent(student);
        }
        if (!attendance.getCourse().getId().equals(request.getCourseId())) {
            Course course = courseRepository.findById(request.getCourseId())
                    .orElseThrow(() -> new ResourceNotFoundException("Course", "id", request.getCourseId()));
            attendance.setCourse(course);
        }

        attendanceMapper.updateEntityFromRequest(request, attendance);
        Attendance updated = attendanceRepository.save(attendance);
        log.info("Updated attendance: id={}", updated.getId());
        return attendanceMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void deleteAttendance(Long id) {
        Attendance attendance = findAttendanceOrThrow(id);
        attendanceRepository.delete(attendance);
        log.info("Deleted attendance: id={}", id);
    }

    private Attendance findAttendanceOrThrow(Long id) {
        return attendanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance", "id", id));
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value;
    }
}
