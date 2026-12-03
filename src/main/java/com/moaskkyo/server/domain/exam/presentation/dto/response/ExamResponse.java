package com.moaskkyo.server.domain.exam.presentation.dto.response;

import com.moaskkyo.server.domain.exam.domain.ExamType;
import java.util.List;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class ExamResponse {

    private final int schoolYear;
    private final int semester;
    private final ExamType type;
    private final int grade;
    private final List<ExamDayResponse> days;
}
