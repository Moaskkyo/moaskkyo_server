package com.moaskkyo.server.domain.supervisor.presentation.dto.response;

import java.time.LocalDate;
import java.util.List;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class GetAdminSupervisorListResponse {

    private final LocalDate date;
    private final List<AdminSupervisorSummaryResponse> supervisors;
}
