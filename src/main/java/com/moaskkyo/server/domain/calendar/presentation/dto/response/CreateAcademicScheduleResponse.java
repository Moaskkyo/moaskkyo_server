package com.moaskkyo.server.domain.calendar.presentation.dto.response;

import com.moaskkyo.server.domain.calendar.domain.Academic;
import com.moaskkyo.server.domain.calendar.domain.ScheduleType;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CreateAcademicScheduleResponse {

    private final ScheduleType type;
    private final Long academicId;
    private final String title;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final String content;

    public static CreateAcademicScheduleResponse from(Academic academic) {
        return new CreateAcademicScheduleResponse(ScheduleType.REGISTERED, academic.getAcademicId(),
                academic.getTitle(), academic.getStartDate(), academic.getEndDate(), academic.getContent());
    }
}
