package com.moaskkyo.server.domain.calendar.presentation.dto.request;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CreateCalendarDetailRequest {

    private String neisKey;
    private String content;
}
