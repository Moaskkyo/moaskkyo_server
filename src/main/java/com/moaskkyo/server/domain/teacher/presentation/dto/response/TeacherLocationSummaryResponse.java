package com.moaskkyo.server.domain.teacher.presentation.dto.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class TeacherLocationSummaryResponse {

    private final Long teacherId;
    private final String teacherName;
    // 배정된 교무실이 없으면 둘 다 null이다.
    private final String placeName;
    private final Integer floor;
}
