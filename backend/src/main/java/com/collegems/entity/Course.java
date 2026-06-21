package com.collegems.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "courses", indexes = {
        @Index(name = "idx_course_code", columnList = "course_code"),
        @Index(name = "idx_course_college", columnList = "college_id"),
        @Index(name = "idx_course_department", columnList = "department_id")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uq_course_code_college", columnNames = {"course_code", "college_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"college", "department", "students", "faculties"})
public class Course extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "course_code", nullable = false, length = 20)
    private String courseCode;

    @Column(name = "course_name", nullable = false, length = 150)
    private String courseName;

    @Column(name = "credit_hours")
    private Integer creditHours;

    @Column(length = 20)
    @Builder.Default
    private String semester = "1";

    @Column(name = "course_type", length = 30)
    @Builder.Default
    private String courseType = "CORE"; // CORE, ELECTIVE, LAB

    @Column(length = 500)
    private String description;

    @Column(name = "max_seats")
    private Integer maxSeats;

    @Column(length = 30)
    @Builder.Default
    private String status = "ACTIVE"; // ACTIVE, INACTIVE

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "college_id", nullable = false, foreignKey = @ForeignKey(name = "fk_course_college"))
    private College college;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", nullable = false, foreignKey = @ForeignKey(name = "fk_course_department"))
    private Department department;

    @ManyToMany(mappedBy = "courses")
    @Builder.Default
    private List<Student> students = new ArrayList<>();

    @ManyToMany(mappedBy = "courses")
    @Builder.Default
    private List<Faculty> faculties = new ArrayList<>();
}
