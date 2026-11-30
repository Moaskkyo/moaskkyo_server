package com.moaskkyo.server.domain.dday.presentation.dto.request;

import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CreateMyDdayRequest {

    private String title;
    private LocalDate targetDate;
}
