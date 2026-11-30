package com.moaskkyo.server.domain.calendar.presentation.dto.request;

import com.moaskkyo.server.domain.calendar.domain.CalendarDetail;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CreateCalendarDetailRequest {

    // yyyyMMdd_제목. 형식만 확인하고, 해당 NEIS 일정이 실제로 있는지는 확인하지 않는다.
    @NotBlank(message = "일정 정보를 확인해 주세요.")
    @Size(max = CalendarDetail.NEIS_KEY_MAX_LENGTH, message = "일정 정보를 확인해 주세요.")
    @Pattern(regexp = "\\d{4}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])_.*\\S.*", message = "일정 정보를 확인해 주세요.")
    private String neisKey;

    @NotBlank(message = "상세 내용을 입력해 주세요.")
    @Size(max = CalendarDetail.CONTENT_MAX_LENGTH, message = "상세 내용은 {max}자 이하로 입력해 주세요.")
    private String content;
}
