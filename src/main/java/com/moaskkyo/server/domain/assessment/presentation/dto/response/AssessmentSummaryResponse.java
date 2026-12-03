package com.moaskkyo.server.domain.assessment.presentation.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.moaskkyo.server.domain.assessment.domain.Assessment;
import java.time.LocalDate;
import java.util.List;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
@JsonInclude(JsonInclude.Include.ALWAYS)
public class AssessmentSummaryResponse {

    private final Long assessmentId;
    private final Long subjectId;
    private final String subjectName;
    private final String title;
    private final int schoolYear;
    private final int grade;
    private final List<Integer> classNumbers;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final String content;

    public static AssessmentSummaryResponse of(Assessment assessment, List<Integer> classNumbers) {
        return AssessmentSummaryResponse.builder()
                .assessmentId(assessment.getAssessmentId())
                .subjectId(assessment.getSubject().getSubjectId())
                .subjectName(assessment.getSubject().getName())
                .title(assessment.getTitle())
                .schoolYear(assessment.getSchoolYear())
                .grade(assessment.getGrade())
                .classNumbers(classNumbers)
                .startDate(assessment.getStartDate())
                .endDate(assessment.getEndDate())
                .content(assessment.getContent())
                .build();
    }
}
