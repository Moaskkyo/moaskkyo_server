package com.moaskkyo.server.domain.exam.presentation.dto.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class ExamSubjectResponse {

    private final int period;
    private final String subjectName;
}
