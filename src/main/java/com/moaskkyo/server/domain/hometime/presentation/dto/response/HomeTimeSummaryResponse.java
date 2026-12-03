package com.moaskkyo.server.domain.hometime.presentation.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.moaskkyo.server.domain.hometime.domain.HomeTime;
import java.time.LocalDate;
import java.time.LocalTime;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class HomeTimeSummaryResponse {

    private final Long homeTimeId;
    private final LocalDate date;

    @JsonFormat(pattern = "HH:mm")
    private final LocalTime dismissalTime;

    public static HomeTimeSummaryResponse from(HomeTime homeTime) {
        return HomeTimeSummaryResponse.builder()
                .homeTimeId(homeTime.getHomeTimeId())
                .date(homeTime.getDate())
                .dismissalTime(homeTime.getDismissalTime())
                .build();
    }
}
