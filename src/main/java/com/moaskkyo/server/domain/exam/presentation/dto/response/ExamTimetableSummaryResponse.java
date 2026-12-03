package com.moaskkyo.server.domain.exam.presentation.dto.response;

import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class ExamTimetableSummaryResponse {

    private final LocalDate date;
    private final int period;
    private final int grade;
    private final int classNumber;
    private final Long subjectId;
    private final String subjectName;
}
