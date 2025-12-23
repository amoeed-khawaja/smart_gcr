package com.smartgrc.backend.app.assessment.dto;

import com.smartgrc.backend.app.assessment.entity.ControlAssessmentItemStatus;
import com.smartgrc.backend.app.assessment.entity.ControlAssessmentStatus;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
public class ControlAssessmentDetailResponse {

    private Long id;
    private String name;
    private String description;

    private Long programId;
    private String programName;

    private Long standardId;
    private String standardCode;
    private String standardName;

    private LocalDate periodStart;
    private LocalDate periodEnd;

    private ControlAssessmentStatus status;

    private int totalControls;
    private int passedCount;
    private int failedCount;
    private int exceptionCount;
    private int notAssessedCount;

    private Instant createdAt;
    private Instant updatedAt;

    private List<Item> items;

    @Data
    @Builder
    public static class Item {
        private Long id;
        private Long controlId;
        private String controlCode;
        private String controlName;

        private ControlAssessmentItemStatus status;
        private Integer score;
        private String comments;
        private String evidenceLinks;

        private LocalDate lastReviewedDate;
        private LocalDate nextReviewDate;

        private Boolean exceptionApproved;
        private String exceptionReason;
        private LocalDate exceptionUntil;
    }
}
