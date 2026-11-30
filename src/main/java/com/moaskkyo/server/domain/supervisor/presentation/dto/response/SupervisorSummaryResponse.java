package com.moaskkyo.server.domain.supervisor.presentation.dto.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class SupervisorSummaryResponse {

    private final int floor;
    private final String teacherName;
}
