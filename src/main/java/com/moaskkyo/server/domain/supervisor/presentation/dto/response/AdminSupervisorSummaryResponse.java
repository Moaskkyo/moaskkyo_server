package com.moaskkyo.server.domain.supervisor.presentation.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

// 배정되지 않은 층은 teacherId · teacherName이 null이다.
@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
@JsonInclude(JsonInclude.Include.ALWAYS)
public class AdminSupervisorSummaryResponse {

    private final int floor;
    private final Long teacherId;
    private final String teacherName;
}
