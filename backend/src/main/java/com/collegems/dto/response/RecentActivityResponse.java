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
public class RecentActivityResponse {
    private String activityType; // STUDENT_ADDED, FACULTY_ADDED, COURSE_ADDED, RESULT_PUBLISHED, etc.
    private String description;
    private String entityName;
    private Long collegeId;
    private String collegeName;
    private LocalDateTime timestamp;
}
