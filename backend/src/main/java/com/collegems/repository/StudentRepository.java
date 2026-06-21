package com.collegems.repository;

import com.collegems.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    List<Student> findByCollegeId(Long collegeId);

    long countByCollegeId(Long collegeId);

    long countByDepartmentId(Long departmentId);

    Optional<Student> findByRollNumber(String rollNumber);

    boolean existsByRollNumber(String rollNumber);

    boolean existsByEmail(String email);

    @Query("SELECT s FROM Student s WHERE s.college.id = :collegeId " +
            "AND (:departmentId IS NULL OR s.department.id = :departmentId) " +
            "AND (:status IS NULL OR s.status = :status) " +
            "AND (:search IS NULL OR LOWER(s.firstName) LIKE :search " +
            "OR LOWER(s.lastName) LIKE :search " +
            "OR LOWER(s.rollNumber) LIKE :search " +
            "OR LOWER(s.email) LIKE :search)")
    Page<Student> searchByCollege(@Param("collegeId") Long collegeId,
                                   @Param("departmentId") Long departmentId,
                                   @Param("status") String status,
                                   @Param("search") String search,
                                   Pageable pageable);

    @Query("SELECT s FROM Student s WHERE " +
            "(:search IS NULL OR LOWER(s.firstName) LIKE :search " +
            "OR LOWER(s.lastName) LIKE :search " +
            "OR LOWER(s.rollNumber) LIKE :search " +
            "OR LOWER(s.email) LIKE :search) " +
            "AND (:status IS NULL OR s.status = :status)")
    Page<Student> searchAll(@Param("search") String search,
                             @Param("status") String status,
                             Pageable pageable);

    @Query("SELECT d.name, COUNT(s) FROM Student s JOIN s.department d " +
            "WHERE s.college.id = :collegeId GROUP BY d.name")
    List<Object[]> countByDepartmentForCollege(@Param("collegeId") Long collegeId);

    @Query("SELECT s.gender, COUNT(s) FROM Student s WHERE s.college.id = :collegeId GROUP BY s.gender")
    List<Object[]> countByGenderForCollege(@Param("collegeId") Long collegeId);

    @Query("SELECT s.currentYear, COUNT(s) FROM Student s WHERE s.college.id = :collegeId GROUP BY s.currentYear")
    List<Object[]> countByYearForCollege(@Param("collegeId") Long collegeId);

    @Query("SELECT c.name, COUNT(s) FROM Student s JOIN s.college c GROUP BY c.name")
    List<Object[]> countByCollegeAll();
}
