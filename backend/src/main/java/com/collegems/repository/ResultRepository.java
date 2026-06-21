package com.collegems.repository;

import com.collegems.entity.Result;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResultRepository extends JpaRepository<Result, Long> {

    List<Result> findByStudentId(Long studentId);

    @Query("SELECT r FROM Result r WHERE r.student.college.id = :collegeId " +
            "AND (:studentId IS NULL OR r.student.id = :studentId) " +
            "AND (:courseId IS NULL OR r.course.id = :courseId) " +
            "AND (:semester IS NULL OR r.semester = :semester) " +
            "AND (:status IS NULL OR r.status = :status)")
    Page<Result> searchByCollege(@Param("collegeId") Long collegeId,
                                  @Param("studentId") Long studentId,
                                  @Param("courseId") Long courseId,
                                  @Param("semester") String semester,
                                  @Param("status") String status,
                                  Pageable pageable);

    @Query("SELECT COUNT(r) FROM Result r WHERE r.student.college.id = :collegeId AND r.status = :status")
    long countByCollegeIdAndStatus(@Param("collegeId") Long collegeId, @Param("status") String status);

    @Query("SELECT COUNT(r) FROM Result r WHERE r.student.college.id = :collegeId")
    long countByCollegeId(@Param("collegeId") Long collegeId);

    @Query("SELECT AVG(r.gradePoint) FROM Result r WHERE r.student.college.id = :collegeId")
    Double averageGradePointForCollege(@Param("collegeId") Long collegeId);

    @Query("SELECT r.grade, COUNT(r) FROM Result r WHERE r.student.college.id = :collegeId GROUP BY r.grade")
    List<Object[]> gradeDistributionForCollege(@Param("collegeId") Long collegeId);

    @Query("SELECT COUNT(r) FROM Result r WHERE r.status = :status")
    long countByStatus(@Param("status") String status);
}
