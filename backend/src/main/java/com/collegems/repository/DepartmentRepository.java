package com.collegems.repository;

import com.collegems.entity.Department;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {

    List<Department> findByCollegeId(Long collegeId);

    Page<Department> findByCollegeId(Long collegeId, Pageable pageable);

    Optional<Department> findByDepartmentCodeAndCollegeId(String departmentCode, Long collegeId);

    boolean existsByDepartmentCodeAndCollegeId(String departmentCode, Long collegeId);

    long countByCollegeId(Long collegeId);

    @Query("SELECT d FROM Department d WHERE d.college.id = :collegeId AND " +
            "(:search IS NULL OR LOWER(d.name) LIKE :search " +
            "OR LOWER(d.departmentCode) LIKE :search)")
    Page<Department> searchByCollege(@Param("collegeId") Long collegeId,
                                      @Param("search") String search,
                                      Pageable pageable);
}
