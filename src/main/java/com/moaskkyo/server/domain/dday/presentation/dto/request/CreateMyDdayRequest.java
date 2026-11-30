package com.moaskkyo.server.domain.dday.presentation.dto.request;

import com.moaskkyo.server.domain.dday.domain.UserDday;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CreateMyDdayRequest {

    @NotBlank(message = "D-day 이름을 입력해 주세요.")
    @Size(max = UserDday.TITLE_MAX_LENGTH, message = "D-day 이름은 {max}자 이하로 입력해 주세요.")
    private String title;

    @NotNull(message = "D-day 날짜를 선택해 주세요.")
    private LocalDate targetDate;
}
