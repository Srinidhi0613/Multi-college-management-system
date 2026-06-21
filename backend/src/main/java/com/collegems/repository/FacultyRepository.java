package com.collegems.repository;

import com.collegems.entity.Faculty;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FacultyRepository extends JpaRepository<Faculty, Long> {

    List<Faculty> findByCollegeId(Long collegeId);

    long countByCollegeId(Long collegeId);

    long countByDepartmentId(Long departmentId);

    Optional<Faculty> findByFacultyCode(String facultyCode);

    boolean existsByFacultyCode(String facultyCode);

    boolean existsByEmail(String email);

    @Query("SELECT f FROM Faculty f WHERE f.college.id = :collegeId " +
            "AND (:departmentId IS NULL OR f.department.id = :departmentId) " +
            "AND (:status IS NULL OR f.status = :status) " +
            "AND (:search IS NULL OR LOWER(f.firstName) LIKE :search " +
            "OR LOWER(f.lastName) LIKE :search " +
            "OR LOWER(f.facultyCode) LIKE :search " +
            "OR LOWER(f.email) LIKE :search)")
    Page<Faculty> searchByCollege(@Param("collegeId") Long collegeId,
                                   @Param("departmentId") Long departmentId,
                                   @Param("status") String status,
                                   @Param("search") String search,
                                   Pageable pageable);

    @Query("SELECT f FROM Faculty f WHERE " +
            "(:search IS NULL OR LOWER(f.firstName) LIKE :search " +
            "OR LOWER(f.lastName) LIKE :search " +
            "OR LOWER(f.facultyCode) LIKE :search " +
            "OR LOWER(f.email) LIKE :search) " +
            "AND (:status IS NULL OR f.status = :status)")
    Page<Faculty> searchAll(@Param("search") String search,
                             @Param("status") String status,
                             Pageable pageable);

    @Query("SELECT d.name, COUNT(f) FROM Faculty f JOIN f.department d " +
            "WHERE f.college.id = :collegeId GROUP BY d.name")
    List<Object[]> countByDepartmentForCollege(@Param("collegeId") Long collegeId);

    @Query("SELECT c.name, COUNT(f) FROM Faculty f JOIN f.college c GROUP BY c.name")
    List<Object[]> countByCollegeAll();
}
