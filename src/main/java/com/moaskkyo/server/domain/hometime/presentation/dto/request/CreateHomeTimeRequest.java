package com.moaskkyo.server.domain.hometime.presentation.dto.request;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CreateHomeTimeRequest {

    @NotNull(message = "날짜를 입력해 주세요.")
    private LocalDate date;

    // HH:mm
    @NotNull(message = "하교 시간을 입력해 주세요.")
    private LocalTime dismissalTime;
}
