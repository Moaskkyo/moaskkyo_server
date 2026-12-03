package com.moaskkyo.server.domain.calendar.presentation.dto.response;

import com.moaskkyo.server.domain.calendar.domain.ScheduleType;
import java.time.LocalDate;
import java.util.List;

public record AdminAcademicScheduleListResponse(LocalDate startDate, LocalDate endDate, List<Schedule> schedules) {

    public record Schedule(ScheduleType type, Long academicId, String title,
                           LocalDate startDate, LocalDate endDate, String content) {
    }
}
