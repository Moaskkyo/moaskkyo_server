package com.moaskkyo.server.domain.calendar.presentation.dto.request;

import com.moaskkyo.server.domain.calendar.domain.Academic;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CreateAcademicScheduleRequest {

    private String title;

    @NotNull(message = "날짜를 선택해 주세요.")
    private LocalDate date;

    @Size(max = Academic.CONTENT_MAX_LENGTH, message = "메모는 {max}자 이하로 입력해 주세요.")
    private String content;

    @NotBlank(message = "일정명을 입력해 주세요.")
    @Size(max = Academic.TITLE_MAX_LENGTH, message = "일정명은 {max}자 이하로 입력해 주세요.")
    public String getTitle() {
        return title == null ? null : title.strip();
    }
}
