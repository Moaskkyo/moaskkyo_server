package com.moaskkyo.server.domain.calendar.presentation.dto.request;

import com.moaskkyo.server.domain.calendar.domain.CalendarDetail;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UpdateCalendarDetailRequest {

    @NotBlank(message = "상세 내용을 입력해 주세요.")
    @Size(max = CalendarDetail.CONTENT_MAX_LENGTH, message = "상세 내용은 {max}자 이하로 입력해 주세요.")
    private String content;
}
