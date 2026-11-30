package com.moaskkyo.server.domain.dday.presentation.dto.response;

import java.time.LocalDate;
import java.util.List;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class GetMyDdayListResponse {

    private final LocalDate serverDate;
    private final List<MyDdaySummaryResponse> ddays;
}
