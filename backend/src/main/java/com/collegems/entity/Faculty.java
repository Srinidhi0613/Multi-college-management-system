package com.collegems.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "faculties", indexes = {
        @Index(name = "idx_faculty_code", columnList = "faculty_code", unique = true),
        @Index(name = "idx_faculty_college", columnList = "college_id"),
        @Index(name = "idx_faculty_department", columnList = "department_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"college", "department", "courses"})
public class Faculty extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "faculty_code", nullable = false, unique = true, length = 20)
    private String facultyCode;

    @Column(name = "first_name", nullable = false, length = 80)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 80)
    private String lastName;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(length = 20)
    private String phone;

    @Column(length = 100)
    private String designation; // Professor, Associate Professor, Assistant Professor

    @Column(length = 150)
    private String qualification;

    @Column(name = "specialization", length = 200)
    private String specialization;

    @Column(name = "joining_date")
    private LocalDate joiningDate;

    @Column(name = "experience_years")
    private Integer experienceYears;

    @Column(length = 20)
    @Builder.Default
    private String gender = "OTHER";

    @Column(length = 30)
    @Builder.Default
    private String status = "ACTIVE"; // ACTIVE, ON_LEAVE, RESIGNED

    @Column(precision = 10)
    private Double salary;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "college_id", nullable = false, foreignKey = @ForeignKey(name = "fk_faculty_college"))
    private College college;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", nullable = false, foreignKey = @ForeignKey(name = "fk_faculty_department"))
    private Department department;

    @ManyToMany
    @JoinTable(
            name = "faculty_courses",
            joinColumns = @JoinColumn(name = "faculty_id"),
            inverseJoinColumns = @JoinColumn(name = "course_id"),
            indexes = {
                    @Index(name = "idx_faculty_courses_faculty", columnList = "faculty_id"),
                    @Index(name = "idx_faculty_courses_course", columnList = "course_id")
            }
    )
    @Builder.Default
    private List<Course> courses = new ArrayList<>();
}
