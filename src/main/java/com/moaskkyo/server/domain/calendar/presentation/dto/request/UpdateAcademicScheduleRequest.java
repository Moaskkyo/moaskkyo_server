package com.moaskkyo.server.domain.calendar.presentation.dto.request;

import com.moaskkyo.server.domain.calendar.domain.Academic;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateAcademicScheduleRequest(
        @NotBlank(message = "일정명을 입력해 주세요.")
        @Size(max = Academic.TITLE_MAX_LENGTH, message = "일정명은 {max}자 이하로 입력해 주세요.")
        String title,
        @Size(max = Academic.CONTENT_MAX_LENGTH, message = "메모는 {max}자 이하로 입력해 주세요.")
        String content) {

    public UpdateAcademicScheduleRequest {
        title = title == null ? null : title.strip();
    }
}
