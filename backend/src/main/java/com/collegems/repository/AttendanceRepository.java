package com.collegems.repository;

import com.collegems.entity.Attendance;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    List<Attendance> findByStudentId(Long studentId);

    Optional<Attendance> findByStudentIdAndCourseIdAndAttendanceDate(Long studentId, Long courseId, LocalDate date);

    @Query("SELECT a FROM Attendance a WHERE a.student.college.id = :collegeId " +
            "AND (:studentId IS NULL OR a.student.id = :studentId) " +
            "AND (:courseId IS NULL OR a.course.id = :courseId) " +
            "AND (:status IS NULL OR a.status = :status)")
    Page<Attendance> searchByCollege(@Param("collegeId") Long collegeId,
                                      @Param("studentId") Long studentId,
                                      @Param("courseId") Long courseId,
                                      @Param("status") String status,
                                      Pageable pageable);

    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.student.college.id = :collegeId AND a.status = :status")
    long countByCollegeIdAndStatus(@Param("collegeId") Long collegeId, @Param("status") String status);

    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.student.college.id = :collegeId")
    long countByCollegeId(@Param("collegeId") Long collegeId);

    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.status = :status")
    long countByStatus(@Param("status") String status);

    @Query("SELECT FUNCTION('TO_CHAR', a.attendanceDate, 'YYYY-MM') as month, " +
            "SUM(CASE WHEN a.status = 'PRESENT' THEN 1 ELSE 0 END), COUNT(a) " +
            "FROM Attendance a WHERE a.student.college.id = :collegeId " +
            "GROUP BY FUNCTION('TO_CHAR', a.attendanceDate, 'YYYY-MM') " +
            "ORDER BY month")
    List<Object[]> monthlyAttendanceTrend(@Param("collegeId") Long collegeId);
}
