package com.collegems.repository;

import com.collegems.entity.College;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CollegeRepository extends JpaRepository<College, Long> {

    Optional<College> findByCollegeCode(String collegeCode);

    boolean existsByCollegeCode(String collegeCode);

    boolean existsByEmail(String email);

    @Query("SELECT c FROM College c WHERE " +
            "(:search IS NULL OR LOWER(c.name) LIKE :search " +
            "OR LOWER(c.collegeCode) LIKE :search " +
            "OR LOWER(c.city) LIKE :search) " +
            "AND (:status IS NULL OR c.status = :status)")
    Page<College> searchColleges(@Param("search") String search,
                                  @Param("status") String status,
                                  Pageable pageable);

    long countByStatus(String status);
}
