package com.moaskkyo.server.domain.calendar.presentation.dto.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class GetCalendarDetailResponse {

    // 내 NEIS 메모일 때만 값이 있다. 수행평가·등록 학사일정이거나 메모가 없으면 null.
    private final Long calendarDetailId;
    private final String content;
}
