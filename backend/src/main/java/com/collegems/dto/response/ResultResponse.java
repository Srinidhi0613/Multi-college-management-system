package com.collegems.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResultResponse {
    private Long id;
    private Long studentId;
    private String studentName;
    private String studentRollNumber;
    private Long courseId;
    private String courseName;
    private String semester;
    private Double marksObtained;
    private Double maxMarks;
    private String grade;
    private Double gradePoint;
    private String status;
    private String examType;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
