package com.moaskkyo.server.domain.supervisor.presentation.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AssignSupervisorRequest {

    @NotNull(message = "날짜를 입력해 주세요.")
    private LocalDate date;

    // 자습 감독 층은 2 · 3 · 4층
    @Min(value = 2, message = "층을 확인해 주세요.")
    @Max(value = 4, message = "층을 확인해 주세요.")
    private int floor;

    @NotNull(message = "선생님을 선택해 주세요.")
    @Positive(message = "선생님을 확인해 주세요.")
    private Long teacherId;
}
