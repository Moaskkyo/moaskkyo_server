package com.moaskkyo.server.domain.dday.presentation.dto.response;

import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class MyDdaySummaryResponse {

    private final Long ddayId;
    private final String title;
    private final LocalDate targetDate;
    private final int remainingDays;
}
