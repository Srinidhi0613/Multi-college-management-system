package com.collegems.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "results", indexes = {
        @Index(name = "idx_result_student", columnList = "student_id"),
        @Index(name = "idx_result_course", columnList = "course_id")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uq_result_student_course_semester", columnNames = {"student_id", "course_id", "semester"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"student", "course"})
public class Result extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false, foreignKey = @ForeignKey(name = "fk_result_student"))
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false, foreignKey = @ForeignKey(name = "fk_result_course"))
    private Course course;

    @Column(nullable = false, length = 20)
    private String semester;

    @Column(name = "marks_obtained")
    private Double marksObtained;

    @Column(name = "max_marks")
    @Builder.Default
    private Double maxMarks = 100.0;

    @Column(length = 5)
    private String grade; // A+, A, B+, B, C, D, F

    @Column(name = "grade_point")
    private Double gradePoint;

    @Column(length = 20)
    @Builder.Default
    private String status = "PASS"; // PASS, FAIL, WITHHELD

    @Column(name = "exam_type", length = 30)
    @Builder.Default
    private String examType = "FINAL"; // FINAL, MIDTERM, QUIZ
}
