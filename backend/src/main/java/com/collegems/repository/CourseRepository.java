package com.collegems.repository;

import com.collegems.entity.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findByCollegeId(Long collegeId);

    long countByCollegeId(Long collegeId);

    long countByDepartmentId(Long departmentId);

    Optional<Course> findByCourseCodeAndCollegeId(String courseCode, Long collegeId);

    boolean existsByCourseCodeAndCollegeId(String courseCode, Long collegeId);

    @Query("SELECT c FROM Course c WHERE c.college.id = :collegeId " +
            "AND (:departmentId IS NULL OR c.department.id = :departmentId) " +
            "AND (:search IS NULL OR LOWER(c.courseName) LIKE :search " +
            "OR LOWER(c.courseCode) LIKE :search)")
    Page<Course> searchByCollege(@Param("collegeId") Long collegeId,
                                  @Param("departmentId") Long departmentId,
                                  @Param("search") String search,
                                  Pageable pageable);
}
